<template>
  <div class="container">
    <div class="notes-header">
      <h1>My Notes</h1>
      <button class="button create-button" @click="createNote">Create Note</button>
    </div>
    <p class="subtitle">Manage your notes and ideas</p>

    <div v-if="notes.length === 0 && !isLoading" class="empty-state">
      <p>No notes yet. Create your first note!</p>
    </div>

    <div v-else-if="isLoading" class="loading">
      <p>Loading notes...</p>
    </div>

    <div v-else class="notes-grid">
      <div
        v-for="note in notes"
        :key="note.id"
        class="note-card"
        @click="viewNote(note.id)"
      >
        <h3 class="note-title">
          {{ note.title }}
          <span v-if="note.attachments && note.attachments.length > 0" class="attachment-badge">
            📎 {{ note.attachments.length }}
          </span>
        </h3>
        <p class="note-content-preview">{{ getContentPreview(note.content) }}</p>
        <div class="note-meta">
          <span class="note-date">{{ formatDate(note.updatedAt) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'NoteList',
  props: {
    token: String
  },
  data() {
    return {
      notes: [],
      isLoading: false,
      errorMessage: ''
    }
  },
  mounted() {
    this.loadNotes()
  },
  methods: {
    getAuthHeaders() {
      return {
        'Authorization': `Bearer ${this.token}`,
        'Content-Type': 'application/json'
      }
    },
    async loadNotes() {
      this.isLoading = true
      this.errorMessage = ''

      try {
        const response = await axios.get('http://localhost:8080/api/notes', {
          headers: this.getAuthHeaders()
        })
        this.notes = response.data
      } catch (error) {
        this.errorMessage = 'Failed to load notes'
        console.error('Error loading notes:', error)
      } finally {
        this.isLoading = false
      }
    },
    getContentPreview(content) {
      if (!content) return 'No content'
      if (content.length <= 150) return content
      return content.substring(0, 150) + '...'
    },
    formatDate(dateString) {
      if (!dateString) return ''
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
      this.$emit('view-note', noteId)
    },
    createNote() {
      this.$emit('create-note')
    }
  }
}
</script>

<style scoped>
.notes-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.notes-header h1 {
  margin: 0;
}

.create-button {
  width: auto;
  padding: 10px 20px;
  margin: 0;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.empty-state p {
  font-size: 18px;
}

.loading {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.notes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 24px;
}

.note-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 2px solid transparent;
  display: flex;
  flex-direction: column;
  min-height: 150px;
}

.note-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  border-color: #667eea;
}

.note-title {
  color: #333;
  margin-bottom: 12px;
  font-size: 20px;
  font-weight: 600;
  line-height: 1.3;
  word-wrap: break-word;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.attachment-badge {
  font-size: 14px;
  color: #667eea;
  font-weight: 500;
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 12px;
}

.note-content-preview {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  flex-grow: 1;
  margin-bottom: 12px;
  word-wrap: break-word;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.note-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid #e0e0e0;
}

.note-date {
  color: #999;
  font-size: 12px;
}
</style>

