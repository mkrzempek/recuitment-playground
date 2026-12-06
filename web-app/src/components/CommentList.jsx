export default function CommentList({ comments }) {
  return comments.map((comment) => (
    <div className="border rounded p-3 mb-2" key={comment.id}>
      <div className="d-flex justify-content-between">
        <strong>{comment.author || comment.authorName}</strong>
        <span className={`badge text-bg-${comment.status === 'PUBLISHED'
          ? 'success'
          : comment.status === 'BLOCKED'
            ? 'danger'
            : 'warning'
        }`}>
          {comment.status}
        </span>
      </div>
      <p className="mb-1">{comment.content || comment.text}</p>
      {comment.moderationReason && (
        <small className="text-danger">{comment.moderationReason}</small>
      )}
    </div>
  ));
}
