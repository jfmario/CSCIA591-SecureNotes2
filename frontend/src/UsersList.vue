<template>
  <div class="container">
    <h1>Users</h1>
    <p class="subtitle">Browse all users and their profiles</p>

    <div v-if="users.length === 0 && !isLoading" class="empty-state">
      <p>No users found.</p>
    </div>

    <div v-else-if="isLoading" class="loading">
      <p>Loading users...</p>
    </div>

    <div v-else class="users-grid">
      <div v-for="user in users" :key="user.id" class="user-card">
        <div class="user-avatar">
          <img
            v-if="user.avatarPath"
            :src="getAvatarUrl(user.avatarPath)"
            alt="Avatar"
            class="avatar-image-small"
          />
          <div v-else class="avatar-placeholder-small">
            <span>{{ user.username.charAt(0).toUpperCase() }}</span>
          </div>
        </div>
        <div class="user-info">
          <h3 class="username">{{ user.username }}</h3>
          <p v-if="user.description" class="user-description">{{ user.description }}</p>
          <p v-else class="user-description placeholder">No description yet</p>
        </div>
        <div class="user-public-notes">
          <button 
            class="button view-notes-button" 
            @click="viewUserPublicNotes(user.id)"
            :disabled="loadingPublicNotes[user.id]"
          >
            {{ loadingPublicNotes[user.id] ? 'Loading...' : `View Public Notes (${userPublicNotesCount[user.id] || 0})` }}
          </button>
          <div v-if="expandedUserId === user.id && userPublicNotes[user.id]" class="public-notes-list">
            <div 
              v-for="note in userPublicNotes[user.id]" 
              :key="note.id" 
              class="note-card" 
              @click="viewNote(note.id)"
            >
              <h4 class="note-title">{{ note.title }}</h4>
              <p class="note-preview">{{ note.content ? (note.content.substring(0, 80) + (note.content.length > 80 ? '...' : '')) : 'No content' }}</p>
              <div class="note-meta">
                <span class="note-date">Updated: {{ formatDate(note.updatedAt) }}</span>
                <span v-if="note.attachments && note.attachments.length > 0" class="attachment-badge">
                  📎 {{ note.attachments.length }}
                </span>
              </div>
            </div>
            <p v-if="userPublicNotes[user.id].length === 0" class="no-public-notes">No public notes</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'UsersList',
  props: {
    token: String
  },
  data() {
    return {
      users: [],
      isLoading: false,
      errorMessage: '',
      userPublicNotes: {},
      userPublicNotesCount: {},
      loadingPublicNotes: {},
      expandedUserId: null
    }
  },
  mounted() {
    this.loadUsers()
  },
  methods: {
    getAuthHeaders() {
      return {
        'Authorization': `Bearer ${this.token}`,
        'Content-Type': 'application/json'
      }
    },
    async loadUsers() {
      this.isLoading = true
      this.errorMessage = ''

      try {
        const response = await axios.get('http://localhost:8080/api/users', {
          headers: this.getAuthHeaders()
        })
        this.users = response.data
        // Load public notes count for each user
        this.users.forEach(user => {
          this.loadPublicNotesCount(user.id)
        })
      } catch (error) {
        this.errorMessage = 'Failed to load users'
        console.error('Error loading users:', error)
      } finally {
        this.isLoading = false
      }
    },
    async loadPublicNotesCount(userId) {
      try {
        const response = await axios.get(`http://localhost:8080/api/notes/public/user/${userId}`, {
          headers: this.getAuthHeaders()
        })
        this.userPublicNotesCount[userId] = response.data.length
      } catch (error) {
        console.error('Error loading public notes count:', error)
        this.userPublicNotesCount[userId] = 0
      }
    },
    async viewUserPublicNotes(userId) {
      if (this.expandedUserId === userId) {
        // Collapse if already expanded
        this.expandedUserId = null
        return
      }
      
      this.expandedUserId = userId
      this.loadingPublicNotes[userId] = true
      
      try {
        const response = await axios.get(`http://localhost:8080/api/notes/public/user/${userId}`, {
          headers: this.getAuthHeaders()
        })
        this.userPublicNotes[userId] = response.data
      } catch (error) {
        console.error('Error loading public notes:', error)
        this.userPublicNotes[userId] = []
      } finally {
        this.loadingPublicNotes[userId] = false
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
      this.$emit('view-note', noteId)
    },
    getAvatarUrl(avatarPath) {
      if (!avatarPath) return null
      return `http://localhost:8080/api/files/${avatarPath}`
    }
  }
}
</script>

<style scoped>
.empty-state {
  text-align: center;
  padding: 40px;
  color: #666;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #666;
}

.users-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

.user-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 2px solid transparent;
}

.user-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  border-color: #667eea;
}

.user-avatar {
  margin-bottom: 16px;
}

.avatar-image-small {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #667eea;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.avatar-placeholder-small {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 32px;
  font-weight: 600;
  border: 3px solid #667eea;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-info {
  width: 100%;
}

.username {
  color: #333;
  margin-bottom: 8px;
  font-size: 20px;
  font-weight: 600;
}

.user-description {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin: 0;
  word-wrap: break-word;
}

.user-description.placeholder {
  color: #999;
  font-style: italic;
}

.user-public-notes {
  margin-top: 16px;
  width: 100%;
}

.view-notes-button {
  width: 100%;
  padding: 10px 16px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.view-notes-button:hover {
  background: #5568d3;
}

.view-notes-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.public-notes-list {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.note-card {
  background: white;
  border-radius: 8px;
  padding: 12px;
  border: 1px solid #e0e0e0;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
}

.note-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border-color: #667eea;
}

.note-title {
  color: #333;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
  word-wrap: break-word;
}

.note-preview {
  color: #666;
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 8px;
  word-wrap: break-word;
}

.note-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.note-date {
  color: #999;
  font-size: 11px;
}

.attachment-badge {
  color: #667eea;
  font-size: 11px;
  font-weight: 500;
}

.no-public-notes {
  color: #999;
  font-style: italic;
  text-align: center;
  padding: 16px;
  font-size: 14px;
}
</style>

