import { useEffect, useState } from 'react';
import {
  createComment,
  createPost,
  deletePost,
  getComments,
  getPosts,
} from './api';

const emptyPost = { title: '', body: '', author: '' };
const emptyComment = { author: '', content: '' };

export default function App() {
  const [posts, setPosts] = useState([]);
  const [selectedPost, setSelectedPost] = useState(null);
  const [comments, setComments] = useState([]);
  const [postForm, setPostForm] = useState(emptyPost);
  const [commentForm, setCommentForm] = useState(emptyComment);
  const [error, setError] = useState('');

  async function loadPosts() {
    try {
      const items = await getPosts();
      setPosts(items);
      setError('');
      if (!selectedPost && items.length) {
        selectPost(items[0]);
      }
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function selectPost(post) {
    setSelectedPost(post);
    try {
      setComments(await getComments(post.id));
      setError('');
    } catch (caught) {
      setError(caught.message);
    }
  }

  useEffect(() => {
    loadPosts();
  }, []);

  async function submitPost(event) {
    event.preventDefault();
    try {
      const post = await createPost(postForm);
      setPostForm(emptyPost);
      await loadPosts();
      await selectPost(post);
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function submitComment(event) {
    event.preventDefault();
    if (!selectedPost) return;
    try {
      await createComment(selectedPost.id, commentForm);
      setCommentForm(emptyComment);
      setComments(await getComments(selectedPost.id));
      setError('');
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function removePost(id) {
    try {
      await deletePost(id);
      setSelectedPost(null);
      setComments([]);
      await loadPosts();
    } catch (caught) {
      setError(caught.message);
    }
  }

  return (
    <main className="container py-4">
      <h1 className="mb-4">Compound Blog</h1>
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-4">
        <section className="col-lg-7">
          <div className="card mb-4">
            <div className="card-header">New post</div>
            <div className="card-body">
              <form onSubmit={submitPost}>
                <div className="mb-3">
                  <input className="form-control" placeholder="Title"
                    value={postForm.title}
                    onChange={(event) =>
                      setPostForm({ ...postForm, title: event.target.value })}
                    required />
                </div>
                <div className="mb-3">
                  <input className="form-control" placeholder="Author"
                    value={postForm.author}
                    onChange={(event) =>
                      setPostForm({ ...postForm, author: event.target.value })}
                    required />
                </div>
                <div className="mb-3">
                  <textarea className="form-control" rows="4" placeholder="Post body"
                    value={postForm.body}
                    onChange={(event) =>
                      setPostForm({ ...postForm, body: event.target.value })}
                    required />
                </div>
                <button className="btn btn-primary" type="submit">Publish post</button>
              </form>
            </div>
          </div>

          <h2 className="h4">Posts</h2>
          {posts.length === 0 && <p className="text-secondary">No posts yet.</p>}
          {posts.map((post) => (
            <article
              className={`card mb-3 ${selectedPost?.id === post.id ? 'border-primary' : ''}`}
              key={post.id}
              onClick={() => selectPost(post)}>
              <div className="card-body">
                <h3 className="h5 card-title">{post.title}</h3>
                <p className="text-secondary mb-2">By {post.author}</p>
                <p className="card-text">{post.body || post.content}</p>
              </div>
            </article>
          ))}
        </section>

        <aside className="col-lg-5">
          <div className="card">
            <div className="card-header d-flex justify-content-between align-items-center">
              <span>Comments</span>
              {selectedPost && (
                <button className="btn btn-sm btn-outline-danger"
                  onClick={() => removePost(selectedPost.id)}>Delete post</button>
              )}
            </div>
            <div className="card-body">
              {!selectedPost ? (
                <p className="text-secondary">Select a post to view comments.</p>
              ) : (
                <>
                  <h2 className="h5">{selectedPost.title}</h2>
                  <form className="mb-4" onSubmit={submitComment}>
                    <div className="mb-2">
                      <input className="form-control" placeholder="Your name"
                        value={commentForm.author}
                        onChange={(event) =>
                          setCommentForm({ ...commentForm, author: event.target.value })}
                        required />
                    </div>
                    <div className="mb-2">
                      <textarea className="form-control" rows="3" placeholder="Comment"
                        value={commentForm.content}
                        onChange={(event) =>
                          setCommentForm({ ...commentForm, content: event.target.value })}
                        required />
                    </div>
                    <button className="btn btn-success" type="submit">Add comment</button>
                  </form>

                  {comments.map((comment) => (
                    <div className="border rounded p-3 mb-2" key={comment.id}>
                      <div className="d-flex justify-content-between">
                        <strong>{comment.author || comment.authorName}</strong>
                        <span className={`badge text-bg-${
                          comment.status === 'PUBLISHED'
                            ? 'success'
                            : comment.status === 'BLOCKED'
                              ? 'danger'
                              : 'warning'
                        }`}>{comment.status}</span>
                      </div>
                      <p className="mb-1">{comment.content || comment.text}</p>
                      {comment.moderationReason && (
                        <small className="text-danger">{comment.moderationReason}</small>
                      )}
                    </div>
                  ))}
                </>
              )}
            </div>
          </div>
        </aside>
      </div>
    </main>
  );
}
