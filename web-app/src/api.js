async function request(url, options = {}) {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw new Error(body.error || `Request failed (${response.status})`);
  }
  if (response.status === 204) {
    return null;
  }
  return response.json();
}

export const getPosts = () => request('/api/posts');
export const createPost = (post) =>
  request('/api/posts', { method: 'POST', body: JSON.stringify(post) });
export const updatePost = (id, post) =>
  request(`/api/posts/${id}`, {
    method: 'PUT',
    body: JSON.stringify(post),
  });
export const getPostHistory = (id) =>
  request(`/api/posts/${id}/history`);
export const deletePost = (id) =>
  request(`/api/posts/${id}`, { method: 'DELETE' });
export const getComments = (postId) =>
  request(`/api/posts/${postId}/comments`);
export const createComment = (postId, comment) =>
  request(`/api/posts/${postId}/comments`, {
    method: 'POST',
    body: JSON.stringify(comment),
  });
