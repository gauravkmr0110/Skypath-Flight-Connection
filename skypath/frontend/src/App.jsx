import { useState } from 'react'
import { SearchForm } from './SearchForm'
import { Results } from './Results'
import './App.css'

const API_BASE = import.meta.env.VITE_API_URL || ''

export default function App() {
  const [state, setState] = useState({
    status: 'idle', // 'idle' | 'loading' | 'success' | 'empty' | 'error'
    itineraries: [],
    error: null,
  })

  async function handleSearch({ origin, destination, date }) {
    setState({ status: 'loading', itineraries: [], error: null })
    const params = new URLSearchParams({ origin: origin.trim().toUpperCase(), destination: destination.trim().toUpperCase(), date: date.trim() })
    try {
      const res = await fetch(`${API_BASE}/api/search?${params}`)
      const data = await res.json().catch(() => ({}))
      if (!res.ok) {
        setState({
          status: 'error',
          itineraries: [],
          error: data.message || data.error || `Request failed (${res.status})`,
        })
        return
      }
      const itineraries = data.itineraries || []
      setState({
        status: itineraries.length ? 'success' : 'empty',
        itineraries,
        error: null,
      })
    } catch (err) {
      setState({
        status: 'error',
        itineraries: [],
        error: err.message || 'Network error. Is the backend running?',
      })
    }
  }

  return (
    <div className="app">
      <header className="header">
        <h1>SkyPath</h1>
        <p>Flight connection search</p>
      </header>
      <SearchForm onSubmit={handleSearch} disabled={state.status === 'loading'} />
      <Results
        status={state.status}
        itineraries={state.itineraries}
        error={state.error}
      />
    </div>
  )
}
