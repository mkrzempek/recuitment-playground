import { useEffect, useState } from 'react';
import * as postService from './services/postService';
import * as commentService from './services/commentService';
import PostForm from './components/PostForm';
import PostList from './components/PostList';
import PostHistory from './components/PostHistory';
import CommentForm from './components/CommentForm';
import CommentList from './components/CommentList';

const emptyPost = { title: '', body: '', author: '' };
const emptyComment = { author: '', content: '' };

export default function App() {
  const [posts, setPosts] = useState([]);
  const [selectedPost, setSelectedPost] = useState(null);
  const [comments, setComments] = useState([]);
  const [postForm, setPostForm] = useState(emptyPost);
  const [commentForm, setCommentForm] = useState(emptyComment);
  const [error, setError] = useState('');
  const [editingPost, setEditingPost] = useState(null);
  const [editForm, setEditForm] = useState(emptyPost);
  const [postHistory, setPostHistory] = useState([]);
  const [showHistory, setShowHistory] = useState(false);

  async function loadPosts() {
    try {
      const items = await postService.loadPosts();
      setPosts(items);
      setError('');
      if (!selectedPost && items.length) {
        await selectPost(items[0]);
      }
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function selectPost(post) {
    setSelectedPost(post);
    setEditingPost(null);
    setShowHistory(false);
    setPostHistory([]);
    try {
      setComments(await commentService.loadComments(post.id));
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
      const post = await postService.publishPost(postForm);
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
      const nextComments = await commentService.addComment(
        selectedPost.id,
        commentForm,
      );
      setCommentForm(emptyComment);
      setComments(nextComments);
      setError('');
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function removePost(id) {
    try {
      await postService.removePost(id);
      setSelectedPost(null);
      setComments([]);
      await loadPosts();
    } catch (caught) {
      setError(caught.message);
    }
  }

  function startEditing(post) {
    setSelectedPost(post);
    setEditingPost(post);
    setEditForm({
      title: post.title,
      body: post.body || post.content || '',
      author: post.author,
    });
  }

  async function submitPostEdit(event) {
    event.preventDefault();
    try {
      const updated = await postService.editPost(editingPost.id, editForm);
      setEditingPost(null);
      setSelectedPost(updated);
      setPostHistory([]);
      setShowHistory(false);
      await loadPosts();
      setError('');
    } catch (caught) {
      setError(caught.message);
    }
  }

  async function togglePostHistory() {
    if (!selectedPost) return;
    if (showHistory) {
      setShowHistory(false);
      return;
    }
    try {
      setPostHistory(await postService.loadPostHistory(selectedPost.id));
      setShowHistory(true);
      setError('');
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
              <PostForm
                form={postForm}
                onChange={setPostForm}
                onSubmit={submitPost}
              />
            </div>
          </div>

          <h2 className="h4">Posts</h2>
          <PostList
            posts={posts}
            selectedPost={selectedPost}
            onSelect={selectPost}
            onEdit={startEditing}
          />
        </section>

        <aside className="col-lg-5">
          <div className="card">
            <div className="card-header d-flex justify-content-between align-items-center">
              <span>Comments</span>
              {selectedPost && (
                <button
                  className="btn btn-sm btn-outline-danger"
                  onClick={() => removePost(selectedPost.id)}
                >
                  Delete post
                </button>
              )}
            </div>
            <div className="card-body">
              {!selectedPost ? (
                <p className="text-secondary">Select a post to view comments.</p>
              ) : (
                <>
                  <h2 className="h5">{selectedPost.title}</h2>

                  {editingPost?.id === selectedPost.id ? (
                    <div className="mb-4 border rounded p-3">
                      <h3 className="h6">Edit post</h3>
                      <PostForm
                        form={editForm}
                        onChange={setEditForm}
                        onSubmit={submitPostEdit}
                        submitLabel="Save"
                      />
                      <button
                        className="btn btn-sm btn-outline-secondary mt-2"
                        type="button"
                        onClick={() => setEditingPost(null)}
                      >
                        Cancel
                      </button>
                    </div>
                  ) : (
                    <button
                      className="btn btn-sm btn-outline-primary mb-3"
                      type="button"
                      onClick={() => startEditing(selectedPost)}
                    >
                      Edit post
                    </button>
                  )}

                  <button
                    className="btn btn-sm btn-outline-secondary mb-3 ms-2"
                    type="button"
                    onClick={togglePostHistory}
                  >
                    {showHistory ? 'Hide history' : 'Show history'}
                  </button>

                  {showHistory && <PostHistory events={postHistory} />}

                  <CommentForm
                    form={commentForm}
                    onChange={setCommentForm}
                    onSubmit={submitComment}
                  />
                  <CommentList comments={comments} />
                </>
              )}
            </div>
          </div>
        </aside>
      </div>
    </main>
  );
}
