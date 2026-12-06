import {
  createPost as createPostRequest,
  deletePost as deletePostRequest,
  getPostHistory,
  getPosts,
  updatePost as updatePostRequest,
} from '../api';

export async function loadPosts() {
  return getPosts();
}

export async function publishPost(post) {
  return createPostRequest(post);
}

export async function editPost(id, post) {
  return updatePostRequest(id, post);
}

export async function removePost(id) {
  await deletePostRequest(id);
}

export async function loadPostHistory(id) {
  return getPostHistory(id);
}
