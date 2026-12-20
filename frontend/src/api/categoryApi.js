import client from './client';

export const getCategories = async () => {
  const response = await client.get('/api/categories');
  return response.data;
};