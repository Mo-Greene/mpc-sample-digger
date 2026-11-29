export default function TopBar({
  presets,
  filters,
  theme,
  onToggleTheme,
  onFilterChange,
  onOpenCollect,
  onRandomDig
}) {
  return (
    <header className="topbar">
      <div className="brand">
        <span className="brand-stripe" />
        <h1>MPC DIGGER</h1>
      </div>

      <div className="filters">
        <select
          aria-label="장르 필터"
          value={filters.genre}
          onChange={(e) => onFilterChange({ genre: e.target.value })}
        >
          <option value="">전체 장르</option>
          {presets.map((p) => (
            <option key={p.genre} value={p.genre}>
              {p.label}
            </option>
          ))}
        </select>

        <select
          aria-label="조회수 필터"
          value={filters.maxViews}
          onChange={(e) => onFilterChange({ maxViews: e.target.value })}
        >
          <option value="">조회수 전체</option>
          <option value="5000">5천 이하</option>
          <option value="50000">5만 이하</option>
          <option value="250000">25만 이하</option>
        </select>

        <label className="toggle-chip">
          <input
            type="checkbox"
            checked={filters.favoriteOnly}
            onChange={(e) => onFilterChange({ favoriteOnly: e.target.checked })}
          />
          <span>즐겨찾기</span>
        </label>

        <span className="topbar-divider" />

        <button type="button" className="btn btn-secondary" onClick={onOpenCollect}>
          + 수집
        </button>
        <button type="button" className="btn btn-primary" onClick={onRandomDig}>
          랜덤 디깅
          <kbd>R</kbd>
        </button>
        <button
          type="button"
          className="btn btn-secondary btn-theme"
          title={theme === "dark" ? "주간 모드로 전환" : "야간 모드로 전환"}
          aria-label={theme === "dark" ? "주간 모드로 전환" : "야간 모드로 전환"}
          onClick={onToggleTheme}
        >
          {theme === "dark" ? (
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="12" cy="12" r="4" />
              <path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41" />
            </svg>
          ) : (
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" />
            </svg>
          )}
        </button>
      </div>
    </header>
  );
}
