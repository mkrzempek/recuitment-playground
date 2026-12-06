export default function CommentForm({ form, onChange, onSubmit }) {
  return (
    <form className="mb-4" onSubmit={onSubmit}>
      <div className="mb-2">
        <input
          className="form-control"
          placeholder="Your name"
          value={form.author}
          onChange={(event) => onChange({ ...form, author: event.target.value })}
          required
        />
      </div>
      <div className="mb-2">
        <textarea
          className="form-control"
          rows="3"
          placeholder="Comment"
          value={form.content}
          onChange={(event) => onChange({ ...form, content: event.target.value })}
          required
        />
      </div>
      <button className="btn btn-success" type="submit">Add comment</button>
    </form>
  );
}
