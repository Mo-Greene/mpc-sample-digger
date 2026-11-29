# MPC Sample Digger

Akai MPC로 PC 오디오 아웃풋을 직접 리샘플링할 때 사용하기 좋은 **YouTube 희귀 샘플 디깅(Digging) 웹 앱**입니다.

## 디렉토리 구조
```text
mpc-sample-digger/
├── back/   # Spring Boot 4 (Java 21) REST API + YouTube 수집기 + 인메모리 저장소 (1차 DB 미사용)
└── front/  # React + Vite 프론트엔드 (MPC A-B 루프 플레이어 & 디깅 UI)
```

### 백엔드 패키지 구조 (`com.mpcdigger`)
```text
com.mpcdigger
├── common/
│   ├── config/      # CORS, YouTube API 프로퍼티 설정
│   └── exception/   # 전역 API 예외 처리
├── track/
│   ├── controller/  # 트랙 목록, 랜덤 디깅, 즐겨찾기, 스킵, A-B 루프 API
│   ├── dto/         # 요청/응답 DTO
│   ├── model/       # 도메인 모델 (SampleTrack, SampleGenre)
│   ├── repository/  # TrackRepository 인터페이스 + InMemoryTrackRepository
│   └── service/     # 트랙 비즈니스 로직
└── youtube/
    ├── client/      # YouTube Data API v3 클라이언트 & 길이 파서
    ├── controller/  # 프리셋 조회 및 수집 API
    ├── dto/         # 수집 요청/응답 DTO
    └── service/     # 희귀도/길이 필터링 및 수집 서비스
```

---

## 1. 백엔드 실행 (`back/`)

### 기본 실행 (DB 없이 즉시 실행)
빈 크레이트로 시작하며, 상단 **`+ 수집`** 버튼으로 YouTube 샘플을 수집해 디깅할 수 있습니다.
```powershell
cd e:\Spring\mpc-sample-digger\back
.\gradlew.bat bootRun
```

### YouTube API 실시간 수집 연동 실행 (`dev` 프로필)
Google Cloud Console에서 **YouTube Data API v3** 활성화 후 무료 API 키를 발급받아 `back/.env.dev`에 입력합니다 (`back/.env.example` 참고):
```powershell
cd e:\Spring\mpc-sample-digger\back
.\gradlew.bat bootRun --args="--spring.profiles.active=dev"
```

### Swagger API 문서
백엔드 실행 후 브라우저에서 확인:
- Swagger UI: **`http://localhost:8080/swagger-ui.html`**
- OpenAPI JSON: **`http://localhost:8080/v3/api-docs`**

---

## 2. 프론트엔드 실행 (`front/`)
Vite 개발 서버가 `/api` 요청을 자동으로 `http://localhost:8080` 백엔드로 프록시합니다.

```powershell
cd e:\Spring\mpc-sample-digger\front
npm install
npm run dev
```
실행 후 브라우저에서 **`http://localhost:5173`** 접속

---

## 단축키 (플레이어 화면)
- `Space`: 랜덤 디깅 (다음 희귀 트랙)
- `[`: 현재 위치를 루프 **A 지점**으로 설정
- `]`: 현재 위치를 루프 **B 지점**으로 설정
- `L`: **A-B 루프 ON/OFF** 토글
- `F`: 즐겨찾기 토글
- `S`: 스킵 후 다음 랜덤 트랙
