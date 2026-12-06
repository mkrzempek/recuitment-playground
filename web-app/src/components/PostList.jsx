export default function PostList({ posts, selectedPost, onSelect, onEdit }) {
  if (posts.length === 0) {
    return <p className="text-secondary">No posts yet.</p>;
  }

  return posts.map((post) => (
    <article
      className={`card mb-3 ${selectedPost?.id === post.id ? 'border-primary' : ''}`}
      key={post.id}
      onClick={() => onSelect(post)}
    >
      <div className="card-body">
        <h3 className="h5 card-title">{post.title}</h3>
        <p className="text-secondary mb-2">By {post.author}</p>
        <p className="card-text">{post.body || post.content}</p>
        <button
          type="button"
          className="btn btn-sm btn-outline-primary"
          onClick={(event) => {
            event.stopPropagation();
            onEdit(post);
          }}
        >
          Edit
        </button>
      </div>
    </article>
  ));
}
