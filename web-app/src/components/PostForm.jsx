export default function PostForm({ form, onChange, onSubmit, submitLabel = 'Publish post' }) {
  return (
    <form onSubmit={onSubmit}>
      <div className="mb-3">
        <input
          className="form-control"
          placeholder="Title"
          value={form.title}
          onChange={(event) => onChange({ ...form, title: event.target.value })}
          required
        />
      </div>
      <div className="mb-3">
        <input
          className="form-control"
          placeholder="Author"
          value={form.author}
          onChange={(event) => onChange({ ...form, author: event.target.value })}
          required
        />
      </div>
      <div className="mb-3">
        <textarea
          className="form-control"
          rows="4"
          placeholder="Post body"
          value={form.body}
          onChange={(event) => onChange({ ...form, body: event.target.value })}
          required
        />
      </div>
      <button className="btn btn-primary" type="submit">{submitLabel}</button>
    </form>
  );
}
