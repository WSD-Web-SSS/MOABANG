import client from './client';

export const getPosts = async ({ categoryId, keyword, sort } = {}) => {
  const response = await client.get('/api/posts', {
    params: {
      categoryId: categoryId ?? undefined,
      keyword: keyword?.trim() || undefined,
      sort: sort || undefined,
    },
  });
  return response.data;
};

export const getMyFeed = async () => {
  const response = await client.get('/api/posts/feed');
  return response.data;
};

export const getPost = async (id) => {
  const response = await client.get(`/api/posts/${id}`);
  return response.data;
};

export const createPost = async (postData) => {
  const response = await client.post('/api/posts', postData);
  return response.data;
};

export const updatePost = async (id, postData) => {
  await client.put(`/api/posts/${id}`, postData);
};

export const deletePost = async (id) => {
  await client.delete(`/api/posts/${id}`);
};