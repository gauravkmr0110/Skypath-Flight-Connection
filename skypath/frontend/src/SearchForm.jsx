import { useState } from 'react'
import './SearchForm.css'

export function SearchForm({ onSubmit, disabled }) {
  const [origin, setOrigin] = useState('')
  const [destination, setDestination] = useState('')
  const [date, setDate] = useState('2024-03-15')
  const [validation, setValidation] = useState({ origin: '', destination: '', date: '' })

  function validate() {
    const o = origin.trim().toUpperCase()
    const d = destination.trim().toUpperCase()
    const err = { origin: '', destination: '', date: '' }
    if (o.length !== 3 || !/^[A-Z]{3}$/.test(o)) err.origin = 'Enter a 3-letter IATA code (e.g. JFK)'
    if (d.length !== 3 || !/^[A-Z]{3}$/.test(d)) err.destination = 'Enter a 3-letter IATA code (e.g. LAX)'
    if (o && d && o === d) {
      err.origin = err.destination = 'Origin and destination must be different'
    }
    const dateVal = date.trim()
    if (!dateVal) err.date = 'Select a date'
    else if (!/^\d{4}-\d{2}-\d{2}$/.test(dateVal)) err.date = 'Use YYYY-MM-DD format'
    setValidation(err)
    return !err.origin && !err.destination && !err.date
  }

  function handleSubmit(e) {
    e.preventDefault()
    if (!validate() || disabled) return
    onSubmit({ origin: origin.trim(), destination: destination.trim(), date: date.trim() })
  }

  return (
    <form className="search-form" onSubmit={handleSubmit}>
      <div className="form-row">
        <label className="field">
          <span>From</span>
          <input
            type="text"
            placeholder="e.g. JFK"
            value={origin}
            onChange={(e) => setOrigin(e.target.value.toUpperCase().slice(0, 3))}
            maxLength={3}
            autoComplete="off"
            disabled={disabled}
            className={validation.origin ? 'invalid' : ''}
          />
          {validation.origin && <span className="field-error">{validation.origin}</span>}
        </label>
        <label className="field">
          <span>To</span>
          <input
            type="text"
            placeholder="e.g. LAX"
            value={destination}
            onChange={(e) => setDestination(e.target.value.toUpperCase().slice(0, 3))}
            maxLength={3}
            autoComplete="off"
            disabled={disabled}
            className={validation.destination ? 'invalid' : ''}
          />
          {validation.destination && <span className="field-error">{validation.destination}</span>}
        </label>
        <label className="field">
          <span>Date</span>
          <input
            type="date"
            value={date}
            onChange={(e) => setDate(e.target.value)}
            disabled={disabled}
            className={validation.date ? 'invalid' : ''}
          />
          {validation.date && <span className="field-error">{validation.date}</span>}
        </label>
      </div>
      <button type="submit" className="btn-search" disabled={disabled}>
        {disabled ? 'Searching…' : 'Search flights'}
      </button>
    </form>
  )
}
