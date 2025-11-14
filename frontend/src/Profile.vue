<template>
  <div class="container">
    <h1>My Profile</h1>
    <p class="subtitle">Manage your profile and avatar</p>

    <div v-if="profile" class="profile-content">
      <div class="avatar-section">
        <div class="avatar-container">
          <img
            v-if="profile.avatarPath"
            :src="getAvatarUrl(profile.avatarPath)"
            alt="Avatar"
            class="avatar-image"
          />
          <div v-else class="avatar-placeholder">
            <span>{{ profile.username.charAt(0).toUpperCase() }}</span>
          </div>
        </div>
        <input
          type="file"
          ref="fileInput"
          @change="handleFileSelect"
          accept="image/jpeg,image/jpg,image/png,image/gif,image/webp"
          style="display: none"
        />
        <button class="button secondary" @click="triggerFileInput">
          {{ profile.avatarPath ? 'Change Avatar' : 'Upload Avatar' }}
        </button>
        <p v-if="selectedFile" class="file-info">Selected: {{ selectedFile.name }}</p>
      </div>

      <form @submit.prevent="updateProfile" class="profile-form">
        <div class="form-group">
          <label for="description">Description</label>
          <textarea
            id="description"
            v-model="description"
            placeholder="Tell us about yourself..."
            maxlength="500"
            rows="4"
          ></textarea>
          <p class="char-count">{{ description.length }}/500</p>
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>

        <button type="submit" class="button" :disabled="isLoading">
          {{ isLoading ? 'Saving...' : 'Save Profile' }}
        </button>
      </form>

      <!-- Public Notes Section -->
      <div class="public-notes-section">
        <h2>Public Notes</h2>
        <p v-if="publicNotes.length === 0" class="no-notes">No public notes yet. Make a note public to share it with other users!</p>
        <div v-else class="notes-list">
          <div v-for="note in publicNotes" :key="note.id" class="note-card" @click="viewNote(note.id)">
            <h3 class="note-title">{{ note.title }}</h3>
            <p class="note-preview">{{ note.content ? (note.content.substring(0, 100) + (note.content.length > 100 ? '...' : '')) : 'No content' }}</p>
            <div class="note-meta">
              <span class="note-date">Updated: {{ formatDate(note.updatedAt) }}</span>
              <span v-if="note.attachments && note.attachments.length > 0" class="attachment-badge">
                📎 {{ note.attachments.length }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="loading">
      <p>Loading profile...</p>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'Profile',
  props: {
    token: String
  },
  data() {
    return {
      profile: null,
      description: '',
      selectedFile: null,
      isLoading: false,
      errorMessage: '',
      successMessage: '',
      publicNotes: [],
      isLoadingNotes: false
    }
  },
  mounted() {
    this.loadProfile()
  },
  watch: {
    profile: {
      handler(newProfile) {
        if (newProfile && newProfile.id) {
          this.loadPublicNotes()
        }
      },
      immediate: true
    }
  },
  methods: {
    getAuthHeaders() {
      return {
        'Authorization': `Bearer ${this.token}`,
        'Content-Type': 'application/json'
      }
    },
    async loadProfile() {
      try {
        const response = await axios.get('http://localhost:8080/api/profile/me', {
          headers: this.getAuthHeaders()
        })
        this.profile = response.data
        this.description = response.data.description || ''
        return response.data
      } catch (error) {
        this.errorMessage = 'Failed to load profile'
        console.error('Error loading profile:', error)
        return null
      }
    },
    async loadPublicNotes() {
      if (!this.profile || !this.profile.id) {
        return
      }
      this.isLoadingNotes = true
      try {
        const response = await axios.get(`http://localhost:8080/api/notes/public/user/${this.profile.id}`, {
          headers: this.getAuthHeaders()
        })
        this.publicNotes = response.data
      } catch (error) {
        console.error('Error loading public notes:', error)
        this.publicNotes = []
      } finally {
        this.isLoadingNotes = false
      }
    },
    getAvatarUrl(avatarPath) {
      if (!avatarPath) return null
      return `http://localhost:8080/api/files/${avatarPath}`
    },
    triggerFileInput() {
      this.$refs.fileInput.click()
    },
    handleFileSelect(event) {
      const file = event.target.files[0]
      if (file) {
        // Validate file size (5MB)
        if (file.size > 5 * 1024 * 1024) {
          this.errorMessage = 'File size must be less than 5MB'
          return
        }
        // Validate file type
        const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
        if (!validTypes.includes(file.type)) {
          this.errorMessage = 'Invalid file type. Please select a JPEG, PNG, GIF, or WebP image'
          return
        }
        this.selectedFile = file
        this.errorMessage = ''
      }
    },
    async updateProfile() {
      this.isLoading = true
      this.errorMessage = ''
      this.successMessage = ''

      try {
        const formData = new FormData()
        if (this.description !== null && this.description !== undefined) {
          formData.append('description', this.description)
        }
        if (this.selectedFile) {
          formData.append('avatar', this.selectedFile)
        }

        const response = await axios.put('http://localhost:8080/api/profile/me', formData, {
          headers: {
            'Authorization': `Bearer ${this.token}`,
            'Content-Type': 'multipart/form-data'
          }
        })

        this.profile = response.data
        this.selectedFile = null
        this.$refs.fileInput.value = ''
        this.successMessage = 'Profile updated successfully!'
        setTimeout(() => {
          this.successMessage = ''
        }, 3000)
        // Reload public notes in case visibility changed
        this.loadPublicNotes()
      } catch (error) {
        if (error.response && error.response.data) {
          if (typeof error.response.data === 'string') {
            try {
              const errorData = JSON.parse(error.response.data)
              this.errorMessage = errorData.message || 'Failed to update profile'
            } catch (e) {
              this.errorMessage = error.response.data || 'Failed to update profile'
            }
          } else if (error.response.data.message) {
            this.errorMessage = error.response.data.message
          } else {
            this.errorMessage = 'Failed to update profile'
          }
        } else {
          this.errorMessage = 'Failed to update profile'
        }
      } finally {
        this.isLoading = false
      }
    },
    formatDate(dateString) {
      if (!dateString) return 'Unknown'
      const date = new Date(dateString)
      return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    viewNote(noteId) {
      // Emit event to parent to navigate to note detail
      this.$emit('view-note', noteId)
    }
  }
}
</script>

<style scoped>
.profile-content {
  margin-top: 24px;
}

.avatar-section {
  text-align: center;
  margin-bottom: 32px;
}

.avatar-container {
  margin-bottom: 16px;
}

.avatar-image {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #667eea;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.avatar-placeholder {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 48px;
  font-weight: 600;
  border: 4px solid #667eea;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.button.secondary {
  background: #6c757d;
  margin-top: 12px;
}

.button.secondary:hover {
  box-shadow: 0 8px 20px rgba(108, 117, 125, 0.4);
}

.file-info {
  margin-top: 8px;
  font-size: 14px;
  color: #666;
}

.profile-form {
  margin-top: 24px;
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

.loading {
  text-align: center;
  padding: 40px;
  color: #666;
}

.public-notes-section {
  margin-top: 48px;
  padding-top: 32px;
  border-top: 2px solid #e0e0e0;
}

.public-notes-section h2 {
  color: #333;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 16px;
}

.no-notes {
  color: #999;
  font-style: italic;
  text-align: center;
  padding: 24px;
}

.notes-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.note-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 16px;
  border: 2px solid #e0e0e0;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
}

.note-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #667eea;
}

.note-title {
  color: #333;
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  word-wrap: break-word;
}

.note-preview {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 12px;
  word-wrap: break-word;
}

.note-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.note-date {
  color: #999;
  font-size: 12px;
}

.attachment-badge {
  color: #667eea;
  font-size: 12px;
  font-weight: 500;
}
</style>

