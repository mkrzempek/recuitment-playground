import {
  createComment as createCommentRequest,
  getComments,
} from '../api';

export async function loadComments(postId) {
  return getComments(postId);
}

export async function addComment(postId, comment) {
  await createCommentRequest(postId, comment);
  return getComments(postId);
}
