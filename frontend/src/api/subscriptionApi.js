import client from './client';

export const subscribeCategory = async (categoryId) => {
    await client.post(`/api/categories/${categoryId}/subscribe`);
};

export const unsubscribeCategory = async (categoryId) => {
    await client.delete(`/api/categories/${categoryId}/subscribe`);
};

export const getMySubscriptions = async () => {
    const response = await client.get('/api/subscriptions');
    return response.data;
};