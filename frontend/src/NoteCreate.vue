<template>
  <div class="container">
    <div class="note-create">
      <div class="note-header">
        <h1>Create Note</h1>
        <button class="button back-button" @click="goBack">← Back to Notes</button>
      </div>
      <p class="subtitle">Create a new note with title and content</p>

      <form @submit.prevent="createNote" class="note-form">
        <div class="form-group">
          <label for="title">Title *</label>
          <input
            id="title"
            v-model="title"
            type="text"
            placeholder="Enter note title"
            required
            maxlength="200"
          />
          <p class="char-count">{{ title.length }}/200</p>
        </div>

        <div class="form-group">
          <label for="content">Content</label>
          <textarea
            id="content"
            v-model="content"
            placeholder="Enter note content..."
            rows="12"
            maxlength="10000"
          ></textarea>
          <p class="char-count">{{ content.length }}/10000</p>
        </div>

        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <div v-if="successMessage" class="success-message">
          {{ successMessage }}
        </div>

        <div class="form-actions">
          <button type="button" class="button cancel-button" @click="goBack">Cancel</button>
          <button type="submit" class="button" :disabled="isLoading || !title.trim()">
            {{ isLoading ? 'Creating...' : 'Create Note' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'NoteCreate',
  props: {
    token: String
  },
  data() {
    return {
      title: '',
      content: '',
      isLoading: false,
      errorMessage: '',
      successMessage: ''
    }
  },
  methods: {
    getAuthHeaders() {
      return {
        'Authorization': `Bearer ${this.token}`,
        'Content-Type': 'application/json'
      }
    },
    async createNote() {
      if (!this.title.trim()) {
        this.errorMessage = 'Title is required'
        return
      }

      this.isLoading = true
      this.errorMessage = ''
      this.successMessage = ''

      try {
        const response = await axios.post(
          'http://localhost:8080/api/notes',
          {
            title: this.title.trim(),
            content: this.content || ''
          },
          {
            headers: this.getAuthHeaders()
          }
        )

        this.successMessage = 'Note created successfully!'
        setTimeout(() => {
          this.$emit('note-created', response.data)
          this.goBack()
        }, 1000)
      } catch (error) {
        if (error.response && error.response.data) {
          if (typeof error.response.data === 'string') {
            try {
              const errorData = JSON.parse(error.response.data)
              this.errorMessage = errorData.message || 'Failed to create note'
            } catch (e) {
              this.errorMessage = error.response.data || 'Failed to create note'
            }
          } else if (error.response.data.message) {
            this.errorMessage = error.response.data.message
          } else {
            this.errorMessage = 'Failed to create note'
          }
        } else {
          this.errorMessage = 'Failed to create note'
        }
      } finally {
        this.isLoading = false
      }
    },
    goBack() {
      this.$emit('back-to-notes')
    }
  }
}
</script>

<style scoped>
.note-create {
  max-width: 800px;
  margin: 0 auto;
}

.note-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.note-header h1 {
  margin: 0;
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

.note-form {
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
</style>

