<template>
  <div class="container">
      <div v-if="note" class="note-detail">
      <div class="note-header">
        <button class="button back-button" @click="goBack">← Back to Notes</button>
        <div class="note-actions" v-if="!isEditMode && isNoteOwner">
          <button class="button edit-button" @click="enableEditMode">Edit</button>
          <button class="button delete-button" @click="confirmDelete">Delete</button>
        </div>
        <div v-if="!isNoteOwner" class="public-note-badge">
          <span>Public Note by {{ note.username }}</span>
        </div>
      </div>

      <!-- View Mode -->
      <div v-if="!isEditMode">
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>
        <h1 class="note-title">{{ note.title }}</h1>
        <div class="note-meta">
          <span class="note-date">Created: {{ formatDate(note.createdAt) }}</span>
          <span class="note-date">Updated: {{ formatDate(note.updatedAt) }}</span>
        </div>
        <div class="note-content">
          <p v-if="note.content" class="content-text">{{ note.content }}</p>
          <p v-else class="content-text placeholder">No content</p>
        </div>

        <!-- File Attachments -->
        <div v-if="note.attachments && note.attachments.length > 0" class="attachments-section">
          <h3 class="attachments-title">Attachments</h3>
          <div class="attachments-list">
            <div v-for="attachment in note.attachments" :key="attachment.id" class="attachment-item">
              <div class="attachment-info">
                <span class="attachment-icon">📎</span>
                <span class="attachment-name">{{ attachment.originalFilename }}</span>
                <span class="attachment-size">({{ formatFileSize(attachment.fileSize) }})</span>
              </div>
              <button class="button download-button" @click="downloadAttachment(attachment.id)">
                Download
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Edit Mode -->
      <div v-else class="edit-form">
        <form @submit.prevent="updateNote">
          <div class="form-group">
            <label for="edit-title">Title *</label>
            <input
              id="edit-title"
              v-model="editTitle"
              type="text"
              placeholder="Enter note title"
              required
              maxlength="200"
            />
            <p class="char-count">{{ editTitle.length }}/200</p>
          </div>

          <div class="form-group">
            <label for="edit-content">Content</label>
            <textarea
              id="edit-content"
              v-model="editContent"
              placeholder="Enter note content..."
              rows="12"
              maxlength="10000"
            ></textarea>
            <p class="char-count">{{ editContent.length }}/10000</p>
          </div>

          <div class="form-group">
            <label class="checkbox-label">
              <input
                type="checkbox"
                v-model="editIsPublic"
                class="checkbox-input"
              />
              <span>Make this note public</span>
            </label>
            <p class="checkbox-help">Public notes are visible to all logged-in users on your profile page</p>
          </div>

          <!-- File Attachments in Edit Mode -->
          <div class="form-group">
            <label>Attachments</label>
            <div v-if="note.attachments && note.attachments.length > 0" class="attachments-list">
              <div v-for="attachment in note.attachments" :key="attachment.id" class="attachment-item">
                <div class="attachment-info">
                  <span class="attachment-icon">📎</span>
                  <span class="attachment-name">{{ attachment.originalFilename }}</span>
                  <span class="attachment-size">({{ formatFileSize(attachment.fileSize) }})</span>
                </div>
                <button 
                  type="button"
                  class="button delete-attachment-button" 
                  @click="deleteAttachment(attachment.id)"
                  :disabled="isDeletingAttachment"
                >
                  {{ isDeletingAttachment ? 'Deleting...' : 'Delete' }}
                </button>
              </div>
            </div>
            <div v-else class="no-attachments">
              <p>No attachments</p>
            </div>
            
            <div class="file-upload-section">
              <input
                type="file"
                ref="fileInput"
                @change="handleFileSelect"
                multiple
                accept="image/*,application/pdf,text/*,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.zip"
                style="display: none"
              />
              <div class="file-upload-controls">
                <button type="button" class="button upload-button" @click="triggerFileInput">
                  Select Files
                </button>
                <button 
                  v-if="selectedFiles.length > 0"
                  type="button" 
                  class="button upload-now-button" 
                  @click="uploadFiles"
                  :disabled="isUploadingFiles"
                >
                  {{ isUploadingFiles ? 'Uploading...' : 'Upload Files' }}
                </button>
              </div>
              <p v-if="selectedFiles.length > 0" class="file-info">
                {{ selectedFiles.length }} file(s) selected (will be uploaded when you save or click "Upload Files")
              </p>
              <div v-if="selectedFiles.length > 0" class="selected-files">
                <div v-for="(file, index) in selectedFiles" :key="index" class="selected-file">
                  <span>{{ file.name }} ({{ formatFileSize(file.size) }})</span>
                  <button type="button" class="remove-file-button" @click="removeFile(index)">×</button>
                </div>
              </div>
            </div>
          </div>

          <div v-if="errorMessage" class="error-message">
            {{ errorMessage }}
          </div>
          <div v-if="successMessage" class="success-message">
            {{ successMessage }}
          </div>

          <div class="form-actions">
            <button type="button" class="button cancel-button" @click="cancelEdit">Cancel</button>
            <button type="submit" class="button" :disabled="isLoading || !editTitle.trim()">
              {{ isLoading ? 'Saving...' : 'Save Changes' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <div v-else-if="isLoading" class="loading">
      <p>Loading note...</p>
    </div>

    <div v-else class="error-state">
      <p>Note not found</p>
      <button class="button" @click="goBack">Back to Notes</button>
    </div>

    <!-- Delete Confirmation Dialog -->
    <div v-if="showDeleteConfirmation" class="modal-overlay" @click="cancelDelete">
      <div class="modal-content" @click.stop>
        <h2>Delete Note</h2>
        <p>Are you sure you want to delete this note? This action cannot be undone.</p>
        <div class="modal-actions">
          <button class="button cancel-button" @click="cancelDelete">Cancel</button>
          <button class="button delete-button" @click="deleteNote" :disabled="isDeleting">
            {{ isDeleting ? 'Deleting...' : 'Delete' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'NoteDetail',
  props: {
    token: String,
    noteId: Number
  },
  data() {
    return {
      note: null,
      currentUser: null,
      isLoading: false,
      isEditMode: false,
      editTitle: '',
      editContent: '',
      editIsPublic: false,
      errorMessage: '',
      successMessage: '',
      showDeleteConfirmation: false,
      isDeleting: false,
      selectedFiles: [],
      isDeletingAttachment: false,
      isUploadingFiles: false
    }
  },
  computed: {
    isNoteOwner() {
      if (!this.note || !this.currentUser) return false
      return this.note.userId === this.currentUser.id
    }
  },
  mounted() {
    this.loadCurrentUser()
    if (this.noteId) {
      this.loadNote()
    }
  },
  watch: {
    noteId(newId) {
      if (newId) {
        this.loadNote()
      }
    }
  },
  methods: {
    getAuthHeaders() {
      return {
        'Authorization': `Bearer ${this.token}`,
        'Content-Type': 'application/json'
      }
    },
    getAuthHeadersMultipart() {
      return {
        'Authorization': `Bearer ${this.token}`,
        'Content-Type': 'multipart/form-data'
      }
    },
    async loadCurrentUser() {
      try {
        const response = await axios.get('http://localhost:8080/api/profile/me', {
          headers: this.getAuthHeaders()
        })
        this.currentUser = response.data
      } catch (error) {
        console.error('Error loading current user:', error)
      }
    },
    async loadNote(preserveEditMode = false) {
      const wasInEditMode = this.isEditMode
      const currentEditTitle = this.editTitle
      const currentEditContent = this.editContent
      this.isLoading = true
      this.errorMessage = ''
      this.successMessage = ''
      if (!preserveEditMode) {
        this.isEditMode = false
        this.selectedFiles = []
        this.$refs.fileInput && (this.$refs.fileInput.value = '')
      }
      this.note = null

      try {
        const response = await axios.get(`http://localhost:8080/api/notes/${this.noteId}`, {
          headers: this.getAuthHeaders()
        })
        this.note = response.data
        if (preserveEditMode && wasInEditMode) {
          // Restore edit mode and fields
          this.isEditMode = true
          this.editTitle = currentEditTitle || this.note.title
          this.editContent = currentEditContent !== undefined ? currentEditContent : (this.note.content || '')
          this.editIsPublic = this.note.isPublic !== undefined ? this.note.isPublic : false
        }
      } catch (error) {
        this.errorMessage = 'Failed to load note'
        console.error('Error loading note:', error)
      } finally {
        this.isLoading = false
      }
    },
    enableEditMode() {
      if (this.note && this.isNoteOwner) {
        this.isEditMode = true
        this.editTitle = this.note.title
        this.editContent = this.note.content || ''
        this.editIsPublic = this.note.isPublic || false
        this.errorMessage = ''
        this.successMessage = ''
        this.selectedFiles = []
      }
    },
    cancelEdit() {
      this.isEditMode = false
      this.editTitle = ''
      this.editContent = ''
      this.editIsPublic = false
      this.errorMessage = ''
      this.successMessage = ''
      this.selectedFiles = []
      this.$refs.fileInput.value = ''
      this.loadNote(false) // Reload to get latest attachments, exit edit mode
    },
    triggerFileInput() {
      this.$refs.fileInput.click()
    },
    handleFileSelect(event) {
      const files = Array.from(event.target.files)
      if (files.length === 0) return

      // Validate file size (10MB)
      const maxSize = 10 * 1024 * 1024
      const validFiles = files.filter(file => {
        if (file.size > maxSize) {
          this.errorMessage = `File ${file.name} exceeds maximum size of 10MB`
          return false
        }
        return true
      })

      if (validFiles.length > 0) {
        this.selectedFiles = [...this.selectedFiles, ...validFiles]
        this.errorMessage = ''
      }
    },
    removeFile(index) {
      this.selectedFiles.splice(index, 1)
    },
    async uploadFiles() {
      if (this.selectedFiles.length === 0) return

      this.isUploadingFiles = true
      this.errorMessage = ''

      try {
        const uploadPromises = this.selectedFiles.map(file => {
          const formData = new FormData()
          formData.append('file', file)
          return axios.post(
            `http://localhost:8080/api/notes/${this.noteId}/attachments`,
            formData,
            {
              headers: {
                'Authorization': `Bearer ${this.token}`,
                'Content-Type': 'multipart/form-data'
              }
            }
          )
        })

        await Promise.all(uploadPromises)
        this.selectedFiles = []
        this.$refs.fileInput.value = ''
        await this.loadNote(true) // Reload to get updated attachments, preserve edit mode
        this.successMessage = 'Files uploaded successfully!'
        setTimeout(() => {
          this.successMessage = ''
        }, 3000)
      } catch (error) {
        if (error.response && error.response.data) {
          if (typeof error.response.data === 'string') {
            try {
              const errorData = JSON.parse(error.response.data)
              this.errorMessage = errorData.message || 'Failed to upload files'
            } catch (e) {
              this.errorMessage = error.response.data || 'Failed to upload files'
            }
          } else if (error.response.data.message) {
            this.errorMessage = error.response.data.message
          } else {
            this.errorMessage = 'Failed to upload files'
          }
        } else {
          this.errorMessage = 'Failed to upload files'
        }
      } finally {
        this.isUploadingFiles = false
      }
    },
    async deleteAttachment(attachmentId) {
      this.isDeletingAttachment = true
      this.errorMessage = ''

      try {
        await axios.delete(
          `http://localhost:8080/api/notes/${this.noteId}/attachments/${attachmentId}`,
          {
            headers: this.getAuthHeaders()
          }
        )
        await this.loadNote(true) // Reload to get updated attachments, preserve edit mode
        this.successMessage = 'Attachment deleted successfully!'
        setTimeout(() => {
          this.successMessage = ''
        }, 3000)
      } catch (error) {
        if (error.response && error.response.data) {
          if (typeof error.response.data === 'string') {
            try {
              const errorData = JSON.parse(error.response.data)
              this.errorMessage = errorData.message || 'Failed to delete attachment'
            } catch (e) {
              this.errorMessage = error.response.data || 'Failed to delete attachment'
            }
          } else if (error.response.data.message) {
            this.errorMessage = error.response.data.message
          } else {
            this.errorMessage = 'Failed to delete attachment'
          }
        } else {
          this.errorMessage = 'Failed to delete attachment'
        }
      } finally {
        this.isDeletingAttachment = false
      }
    },
    async downloadAttachment(attachmentId) {
      try {
        const response = await axios.get(
          `http://localhost:8080/api/notes/${this.noteId}/attachments/${attachmentId}/download`,
          {
            headers: this.getAuthHeaders(),
            responseType: 'blob'
          }
        )

        // Find the attachment to get the original filename
        const attachment = this.note.attachments.find(a => a.id === attachmentId)
        const filename = attachment ? attachment.originalFilename : 'download'

        // Create a blob URL and trigger download
        const url = window.URL.createObjectURL(new Blob([response.data]))
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', filename)
        document.body.appendChild(link)
        link.click()
        link.remove()
        window.URL.revokeObjectURL(url)
      } catch (error) {
        this.errorMessage = 'Failed to download file'
        console.error('Error downloading file:', error)
      }
    },
    async updateNote() {
      if (!this.editTitle.trim()) {
        this.errorMessage = 'Title is required'
        return
      }

      this.isLoading = true
      this.errorMessage = ''
      this.successMessage = ''

      try {
        // Update the note
        const response = await axios.put(
          `http://localhost:8080/api/notes/${this.noteId}`,
          {
            title: this.editTitle.trim(),
            content: this.editContent || '',
            isPublic: this.editIsPublic
          },
          {
            headers: this.getAuthHeaders()
          }
        )

        this.note = response.data

        // Upload any new files if there are any
        if (this.selectedFiles.length > 0) {
          await this.uploadFiles()
        } else {
          await this.loadNote() // Reload to get latest data
        }

        this.isEditMode = false
        if (this.selectedFiles.length === 0) {
          this.successMessage = 'Note updated successfully!'
          setTimeout(() => {
            this.successMessage = ''
          }, 3000)
        }
      } catch (error) {
        if (error.response && error.response.data) {
          if (typeof error.response.data === 'string') {
            try {
              const errorData = JSON.parse(error.response.data)
              this.errorMessage = errorData.message || 'Failed to update note'
            } catch (e) {
              this.errorMessage = error.response.data || 'Failed to update note'
            }
          } else if (error.response.data.message) {
            this.errorMessage = error.response.data.message
          } else {
            this.errorMessage = 'Failed to update note'
          }
        } else {
          this.errorMessage = 'Failed to update note'
        }
      } finally {
        this.isLoading = false
      }
    },
    confirmDelete() {
      this.showDeleteConfirmation = true
    },
    cancelDelete() {
      this.showDeleteConfirmation = false
    },
    async deleteNote() {
      this.isDeleting = true
      this.errorMessage = ''

      try {
        await axios.delete(`http://localhost:8080/api/notes/${this.noteId}`, {
          headers: this.getAuthHeaders()
        })

        this.showDeleteConfirmation = false
        this.$emit('note-deleted')
        this.goBack()
      } catch (error) {
        this.showDeleteConfirmation = false
        if (error.response && error.response.data) {
          if (typeof error.response.data === 'string') {
            try {
              const errorData = JSON.parse(error.response.data)
              this.errorMessage = errorData.message || 'Failed to delete note'
            } catch (e) {
              this.errorMessage = error.response.data || 'Failed to delete note'
            }
          } else if (error.response.data.message) {
            this.errorMessage = error.response.data.message
          } else {
            this.errorMessage = 'Failed to delete note'
          }
        } else {
          this.errorMessage = 'Failed to delete note'
        }
      } finally {
        this.isDeleting = false
      }
    },
    formatDate(dateString) {
      if (!dateString) return 'Unknown'
      const date = new Date(dateString)
      return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    formatFileSize(bytes) {
      if (!bytes) return '0 B'
      if (bytes < 1024) return bytes + ' B'
      if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
      return (bytes / (1024 * 1024)).toFixed(2) + ' MB'
    },
    goBack() {
      this.$emit('back-to-notes')
    }
  }
}
</script>

<style scoped>
.note-detail {
  max-width: 800px;
  margin: 0 auto;
}

.note-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 12px;
}

.back-button {
  width: auto;
  padding: 10px 20px;
  margin: 0;
  background: #6c757d;
}

.back-button:hover {
  box-shadow: 0 8px 20px rgba(108, 117, 125, 0.4);
}

.note-actions {
  display: flex;
  gap: 12px;
}

.edit-button {
  width: auto;
  padding: 10px 20px;
  margin: 0;
  background: #667eea;
}

.edit-button:hover {
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.delete-button {
  width: auto;
  padding: 10px 20px;
  margin: 0;
  background: #e74c3c;
}

.delete-button:hover {
  box-shadow: 0 8px 20px rgba(231, 76, 60, 0.4);
}

.note-title {
  color: #333;
  margin-bottom: 16px;
  font-size: 32px;
  font-weight: 700;
  line-height: 1.3;
  word-wrap: break-word;
}

.note-meta {
  display: flex;
  gap: 24px;
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e0e0e0;
  flex-wrap: wrap;
}

.note-date {
  color: #999;
  font-size: 14px;
}

.note-content {
  margin-top: 24px;
  margin-bottom: 32px;
}

.content-text {
  color: #333;
  font-size: 16px;
  line-height: 1.8;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.content-text.placeholder {
  color: #999;
  font-style: italic;
}

.attachments-section {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 2px solid #e0e0e0;
}

.attachments-title {
  color: #333;
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
}

.attachments-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.attachment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
}

.attachment-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.attachment-icon {
  font-size: 20px;
}

.attachment-name {
  color: #333;
  font-weight: 500;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.attachment-size {
  color: #999;
  font-size: 14px;
}

.download-button {
  width: auto;
  padding: 8px 16px;
  margin: 0;
  background: #667eea;
  font-size: 14px;
}

.download-button:hover {
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.delete-attachment-button {
  width: auto;
  padding: 8px 16px;
  margin: 0;
  background: #e74c3c;
  font-size: 14px;
}

.delete-attachment-button:hover {
  box-shadow: 0 4px 12px rgba(231, 76, 60, 0.4);
}

.edit-form {
  margin-top: 24px;
}

.form-group {
  margin-bottom: 20px;
}

label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
  font-size: 14px;
}

input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

input:focus {
  outline: none;
  border-color: #667eea;
}

textarea {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 16px;
  font-family: inherit;
  resize: vertical;
  transition: border-color 0.3s;
  line-height: 1.6;
}

textarea:focus {
  outline: none;
  border-color: #667eea;
}

.char-count {
  text-align: right;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.error-message {
  color: #e74c3c;
  font-size: 14px;
  margin-top: 8px;
}

.success-message {
  color: #27ae60;
  font-size: 14px;
  margin-top: 8px;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.form-actions .button {
  flex: 1;
  margin: 0;
}

.cancel-button {
  background: #6c757d;
}

.cancel-button:hover {
  box-shadow: 0 8px 20px rgba(108, 117, 125, 0.4);
}

.file-upload-section {
  margin-top: 12px;
}

.file-upload-controls {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.upload-button {
  width: auto;
  padding: 10px 20px;
  margin: 0;
  background: #28a745;
}

.upload-button:hover {
  box-shadow: 0 8px 20px rgba(40, 167, 69, 0.4);
}

.upload-now-button {
  width: auto;
  padding: 10px 20px;
  margin: 0;
  background: #667eea;
}

.upload-now-button:hover {
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.upload-now-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.file-info {
  margin-top: 8px;
  font-size: 14px;
  color: #666;
}

.selected-files {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.selected-file {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #e0e0e0;
  font-size: 14px;
}

.remove-file-button {
  background: #e74c3c;
  color: white;
  border: none;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  cursor: pointer;
  font-size: 18px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.remove-file-button:hover {
  background: #c0392b;
}

.no-attachments {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  color: #999;
  font-size: 14px;
  text-align: center;
}

.loading {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.error-state {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.error-state p {
  font-size: 18px;
  margin-bottom: 24px;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: white;
  border-radius: 12px;
  padding: 32px;
  max-width: 500px;
  width: 100%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.modal-content h2 {
  color: #333;
  margin-bottom: 16px;
  font-size: 24px;
  font-weight: 700;
}

.modal-content p {
  color: #666;
  margin-bottom: 24px;
  line-height: 1.6;
}

.modal-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.modal-actions .button {
  width: auto;
  padding: 10px 20px;
  margin: 0;
}

.modal-actions .cancel-button {
  background: #6c757d;
}

.modal-actions .delete-button {
  background: #e74c3c;
}

.public-note-badge {
  padding: 8px 16px;
  background: #e8f4f8;
  border-radius: 8px;
  color: #2c3e50;
  font-size: 14px;
  font-weight: 500;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-weight: 500;
  color: #333;
}

.checkbox-input {
  width: auto;
  margin: 0;
  cursor: pointer;
}

.checkbox-help {
  margin-top: 4px;
  font-size: 12px;
  color: #666;
  font-style: italic;
}
</style>
