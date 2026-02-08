import './Results.css'

function formatTime(iso) {
  if (!iso) return '–'
  const d = new Date(iso)
  return d.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', hour12: false })
}

function Segment({ seg }) {
  return (
    <div className="segment">
      <div className="segment-route">
        <span className="airport">{seg.origin}</span>
        <span className="duration">{seg.duration}</span>
        <span className="airport">{seg.destination}</span>
      </div>
      <div className="segment-meta">
        {seg.flightNumber} · {seg.airline} · {seg.aircraft}
      </div>
      <div className="segment-times">
        {formatTime(seg.departureTime)} → {formatTime(seg.arrivalTime)}
      </div>
    </div>
  )
}

function Layover({ lay }) {
  return (
    <div className="layover">
      <span className="layover-label">Layover {lay.airport}</span>
      <span className="layover-duration">{lay.duration}</span>
      <span className="layover-times">
        {formatTime(lay.arrivalTime)} – {formatTime(lay.departureTime)}
      </span>
    </div>
  )
}

function ItineraryCard({ itinerary, index }) {
  return (
    <article className="itinerary-card">
      <div className="itinerary-header">
        <span className="itinerary-badge">Option {index + 1}</span>
        <span className="itinerary-total-duration">{itinerary.totalDuration}</span>
        <span className="itinerary-price">${Number(itinerary.totalPrice).toFixed(2)}</span>
      </div>
      <div className="itinerary-body">
        {itinerary.segments?.map((seg, i) => (
          <div key={i}>
            <Segment seg={seg} />
            {itinerary.layovers?.[i] && <Layover lay={itinerary.layovers[i]} />}
          </div>
        ))}
      </div>
    </article>
  )
}

export function Results({ status, itineraries, error }) {
  if (status === 'idle') {
    return (
      <div className="results results-idle">
        <p>Enter origin, destination and date, then search.</p>
      </div>
    )
  }

  if (status === 'loading') {
    return (
      <div className="results results-loading">
        <div className="spinner" aria-hidden />
        <p>Searching for flights…</p>
      </div>
    )
  }

  if (status === 'error') {
    return (
      <div className="results results-error">
        <p className="error-message">{error}</p>
      </div>
    )
  }

  if (status === 'empty') {
    return (
      <div className="results results-empty">
        <p>No itineraries found for this search.</p>
        <p className="muted">Try another date or route.</p>
      </div>
    )
  }

  return (
    <div className="results results-success">
      <h2 className="results-heading">{itineraries.length} itinerary{itineraries.length !== 1 ? 's' : ''} found</h2>
      <div className="itinerary-list">
        {itineraries.map((it, i) => (
          <ItineraryCard key={i} itinerary={it} index={i} />
        ))}
      </div>
    </div>
  )
}
