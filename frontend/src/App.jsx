import { useEffect, useState } from 'react';
import BoardHeader from './components/BoardHeader';
import PostList from './components/PostList';
import PostDetail from './components/PostDetail';
import { mockPosts } from './mock/posts';
import './App.css';

const DEFAULT_CATEGORIES = [
  { categoryId: 1, name: '공지' },
  { categoryId: 2, name: '공간 대여' },
  { categoryId: 3, name: '행사/공연' },
  { categoryId: 4, name: '학회/동아리' },
  { categoryId: 5, name: '분실물' },
];

export default function App() {
  const [categories, setCategories] = useState(DEFAULT_CATEGORIES);
  const [selectedCategoryId, setSelectedCategoryId] = useState(null);
  const [keyword, setKeyword] = useState('');
  const [selectedPostId, setSelectedPostId] = useState(null); // null이면 목록, 값이 있으면 상세 화면

  // 카테고리나 검색어를 바꾸면 목록 화면으로 돌아간다
  const handleSelectCategory = (categoryId) => {
    setSelectedCategoryId(categoryId);
    setSelectedPostId(null);
  };
  const handleSearch = (value) => {
    setKeyword(value);
    setSelectedPostId(null);
  };

  useEffect(() => {
    const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

    fetch(`${apiBaseUrl}/api/categories`)
        .then((res) => {
          if (!res.ok) throw new Error('카테고리 조회 실패');
          return res.json();
        })
        .then((data) => {
          if (Array.isArray(data) && data.length > 0) {
            setCategories(data);
          }
        })
        .catch(() => {
          // 배포 환경 등 로컬 백엔드 미연결 시 기본 카테고리 유지
        });
  }, []);

  const selectedCategoryName =
      categories.find((c) => c.categoryId === selectedCategoryId)?.name || '전체';

  return (
      <div className="app-container">
        <BoardHeader
            categories={categories}
            selectedCategoryId={selectedCategoryId}
            onSelectCategory={handleSelectCategory}
            keyword={keyword}
            onSearch={handleSearch}
        />

        <main className="board-content">
          <div className="filter-status">
          <span>
            현재 카테고리: <strong>{selectedCategoryName}</strong>
          </span>
            {keyword && (
                <span className="keyword-tag">
              검색어: <strong>"{keyword}"</strong>
            </span>
            )}
          </div>

          {selectedPostId === null ? (
              <PostList
                  posts={mockPosts}
                  categories={categories}
                  selectedCategoryId={selectedCategoryId}
                  keyword={keyword}
                  onSelectPost={setSelectedPostId}
              />
          ) : (
              <PostDetail
                  post={mockPosts.find((p) => p.id === selectedPostId)}
                  categories={categories}
                  onBack={() => setSelectedPostId(null)}
              />
          )}
        </main>
      </div>
  );
}