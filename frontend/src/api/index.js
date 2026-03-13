import http from './http'

export const login = (data) => http.post('/api/auth/login', data)
export const logout = () => http.post('/api/auth/logout')
export const getAuthInfo = () => http.get('/api/auth/info')
export const getAiStatus = () => http.get('/api/system/ai-status')

export const recommendDiet = (data) => http.post('/api/diet/recommend', data)
export const regenerateDiet = (recordId) => http.post(`/api/diet/regenerate/${recordId}`)

export const getRecordPage = (params) => http.get('/api/record/page', { params })
export const getRecordDetail = (id) => http.get(`/api/record/${id}`)
export const deleteRecord = (id) => http.delete(`/api/record/${id}`)

export const addFavorite = (recordId) => http.post(`/api/favorite/add/${recordId}`)
export const removeFavorite = (recordId) => http.delete(`/api/favorite/${recordId}`)
export const getFavoritePage = (params) => http.get('/api/favorite/page', { params })

export const getPromptTemplatePage = (params) => http.get('/api/prompt-template/page', { params })
export const savePromptTemplate = (data) => http.post('/api/prompt-template/save', data)
