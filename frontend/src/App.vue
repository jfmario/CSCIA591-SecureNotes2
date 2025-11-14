<template>
  <div class="app">
    <nav v-if="isAuthenticated" class="navbar">
      <div class="nav-content">
        <h1 class="nav-title">VibeNotes</h1>
        <div class="nav-links">
          <a @click="currentView = 'notes'" :class="{ active: isNotesView }">Notes</a>
          <a @click="currentView = 'profile'" :class="{ active: currentView === 'profile' }">Profile</a>
          <a @click="currentView = 'users'" :class="{ active: currentView === 'users' }">Users</a>
          <a @click="logout" class="logout-link">Logout</a>
        </div>
      </div>
    </nav>

    <div class="main-content">
      <div v-if="!isAuthenticated" class="auth-container">
        <div class="container">
          <h1>VibeNotes</h1>
          <p class="subtitle">Secure Notes Application</p>

          <div v-if="isLoginMode">
            <h2 style="margin-bottom: 24px; text-align: center; color: #333;">Login</h2>
            <form @submit.prevent="login">
              <div class="form-group">
                <label for="login-username">Username</label>
                <input
                  id="login-username"
                  v-model="loginForm.username"
                  type="text"
                  placeholder="Enter your username"
                  required
                />
              </div>
              <div class="form-group">
                <label for="login-password">Password</label>
                <input
                  id="login-password"
                  v-model="loginForm.password"
                  type="password"
                  placeholder="Enter your password"
                  required
                />
              </div>
              <div v-if="errorMessage" class="error-message">
                {{ errorMessage }}
              </div>
              <div v-if="successMessage" class="success-message">
                {{ successMessage }}
              </div>
              <button type="submit" class="button" :disabled="isLoading">
                {{ isLoading ? 'Logging in...' : 'Login' }}
              </button>
            </form>
            <div class="toggle-form">
              Don't have an account?
              <a @click="toggleMode">Register here</a>
            </div>
          </div>

          <div v-else>
            <h2 style="margin-bottom: 24px; text-align: center; color: #333;">Register</h2>
            <form @submit.prevent="register">
              <div class="form-group">
                <label for="register-username">Username</label>
                <input
                  id="register-username"
                  v-model="registerForm.username"
                  type="text"
                  placeholder="Choose a username (min 3 characters)"
                  required
                  minlength="3"
                  maxlength="50"
                />
              </div>
              <div class="form-group">
                <label for="register-password">Password</label>
                <input
                  id="register-password"
                  v-model="registerForm.password"
                  type="password"
                  placeholder="Choose a password (min 8 characters)"
                  required
                  minlength="8"
                />
              </div>
              <div v-if="errorMessage" class="error-message">
                {{ errorMessage }}
              </div>
              <div v-if="successMessage" class="success-message">
                {{ successMessage }}
              </div>
              <button type="submit" class="button" :disabled="isLoading">
                {{ isLoading ? 'Registering...' : 'Register' }}
              </button>
            </form>
            <div class="toggle-form">
              Already have an account?
              <a @click="toggleMode">Login here</a>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="view-container">
        <NoteList
          v-if="currentView === 'notes'"
          :token="token"
          :key="notesListKey"
          @view-note="viewNote"
          @create-note="createNote"
        />
        <NoteDetail
          v-if="currentView === 'note-detail'"
          :token="token"
          :note-id="selectedNoteId"
          :key="selectedNoteId"
          @back-to-notes="backToNotes"
          @note-deleted="handleNoteDeleted"
        />
        <NoteCreate
          v-if="currentView === 'note-create'"
          :token="token"
          @note-created="handleNoteCreated"
          @back-to-notes="backToNotes"
        />
        <Profile v-if="currentView === 'profile'" :token="token" @view-note="viewNote" />
        <UsersList v-if="currentView === 'users'" :token="token" @view-note="viewNote" />
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import Profile from './Profile.vue'
import UsersList from './UsersList.vue'
import NoteList from './NoteList.vue'
import NoteDetail from './NoteDetail.vue'
import NoteCreate from './NoteCreate.vue'

export default {
  name: 'App',
  components: {
    Profile,
    UsersList,
    NoteList,
    NoteDetail,
    NoteCreate
  },
  data() {
    return {
      isLoginMode: true,
      isLoading: false,
      errorMessage: '',
      successMessage: '',
      isAuthenticated: false,
      username: '',
      token: '',
      currentView: 'notes',
      selectedNoteId: null,
      notesListKey: 0,
      loginForm: {
        username: '',
        password: ''
      },
      registerForm: {
        username: '',
        password: ''
      }
    }
  },
  mounted() {
    // Check if user is already authenticated
    const token = localStorage.getItem('token')
    const username = localStorage.getItem('username')
    if (token && username) {
      this.token = token
      this.username = username
      this.isAuthenticated = true
      this.currentView = 'notes'
    }
  },
  computed: {
    isNotesView() {
      return this.currentView === 'notes' || 
             this.currentView === 'note-detail' || 
             this.currentView === 'note-create'
    }
  },
  methods: {
    toggleMode() {
      this.isLoginMode = !this.isLoginMode
      this.errorMessage = ''
      this.successMessage = ''
    },
    async login() {
      this.isLoading = true
      this.errorMessage = ''
      this.successMessage = ''

      try {
        const response = await axios.post('http://localhost:8080/api/auth/login', {
          username: this.loginForm.username,
          password: this.loginForm.password
        })

        if (response.data.token) {
          this.token = response.data.token
          this.username = response.data.username
          this.isAuthenticated = true
          this.currentView = 'notes'
          localStorage.setItem('token', this.token)
          localStorage.setItem('username', this.username)
          this.successMessage = 'Login successful!'
          this.loginForm.username = ''
          this.loginForm.password = ''
        }
      } catch (error) {
        if (error.response && error.response.data && error.response.data.message) {
          this.errorMessage = error.response.data.message
        } else {
          this.errorMessage = 'Login failed. Please check your credentials.'
        }
      } finally {
        this.isLoading = false
      }
    },
    async register() {
      this.isLoading = true
      this.errorMessage = ''
      this.successMessage = ''

      try {
        const response = await axios.post('http://localhost:8080/api/auth/register', {
          username: this.registerForm.username,
          password: this.registerForm.password
        })

        if (response.data.token) {
          this.token = response.data.token
          this.username = response.data.username
          this.isAuthenticated = true
          this.currentView = 'notes'
          localStorage.setItem('token', this.token)
          localStorage.setItem('username', this.username)
          this.successMessage = 'Registration successful!'
          this.registerForm.username = ''
          this.registerForm.password = ''
        }
      } catch (error) {
        if (error.response && error.response.data && error.response.data.message) {
          this.errorMessage = error.response.data.message
        } else {
          this.errorMessage = 'Registration failed. Username may already exist.'
        }
      } finally {
        this.isLoading = false
      }
    },
    logout() {
      this.isAuthenticated = false
      this.username = ''
      this.token = ''
      this.currentView = 'notes'
      this.selectedNoteId = null
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      this.errorMessage = ''
      this.successMessage = ''
    },
    viewNote(noteId) {
      this.selectedNoteId = noteId
      this.currentView = 'note-detail'
    },
    createNote() {
      this.selectedNoteId = null
      this.currentView = 'note-create'
    },
    backToNotes() {
      this.selectedNoteId = null
      this.currentView = 'notes'
    },
    handleNoteCreated(note) {
      this.refreshNotesList()
      this.backToNotes()
    },
    handleNoteDeleted() {
      this.refreshNotesList()
    },
    refreshNotesList() {
      // Force NoteList component to reload by changing its key
      this.notesListKey += 1
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
}

.app {
  min-height: 100vh;
}

.navbar {
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 16px 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.nav-title {
  color: #333;
  font-size: 24px;
  font-weight: 700;
  margin: 0;
}

.nav-links {
  display: flex;
  gap: 24px;
  align-items: center;
}

.nav-links a {
  color: #666;
  text-decoration: none;
  cursor: pointer;
  font-weight: 500;
  transition: color 0.2s;
  padding: 8px 16px;
  border-radius: 8px;
}

.nav-links a:hover {
  color: #667eea;
  background: #f0f0f0;
}

.nav-links a.active {
  color: #667eea;
  background: #f0f0f0;
}

.nav-links .logout-link {
  color: #e74c3c;
}

.nav-links .logout-link:hover {
  color: #c0392b;
  background: #ffe0e0;
}

.main-content {
  padding: 40px 20px;
}

.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 80px);
}

.view-container {
  max-width: 1200px;
  margin: 0 auto;
}

.container {
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  padding: 40px;
  max-width: 600px;
  margin: 0 auto;
}

h1 {
  color: #333;
  margin-bottom: 8px;
  font-size: 32px;
  font-weight: 700;
  text-align: center;
}

.subtitle {
  color: #666;
  text-align: center;
  margin-bottom: 32px;
  font-size: 14px;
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

.button {
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  margin-top: 8px;
}

.button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.button:active {
  transform: translateY(0);
}

.button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.toggle-form {
  text-align: center;
  margin-top: 24px;
  color: #666;
  font-size: 14px;
}

.toggle-form a {
  color: #667eea;
  cursor: pointer;
  text-decoration: none;
  font-weight: 600;
}

.toggle-form a:hover {
  text-decoration: underline;
}
</style>
