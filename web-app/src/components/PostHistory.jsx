export default function PostHistory({ events }) {
  return (
    <div className="mb-4">
      {events.map((event) => (
        <div className="border rounded p-2 mb-2" key={event.eventId}>
          <div className="d-flex justify-content-between">
            <strong>Version {event.version}</strong>
            <span className="badge text-bg-secondary">{event.type}</span>
          </div>
          {event.type === 'UPDATED' ? (
            <small className="text-secondary">
              Changed from "{event.previousTitle}" / "{event.previousBody}"
              {' '}to "{event.title}" / "{event.body}"
            </small>
          ) : (
            <small className="text-secondary">
              {event.title} - {event.author}
            </small>
          )}
          <div>
            <small>{new Date(event.occurredAt).toLocaleString()}</small>
          </div>
        </div>
      ))}
    </div>
  );
}
