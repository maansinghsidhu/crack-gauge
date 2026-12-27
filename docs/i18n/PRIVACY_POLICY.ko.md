# 개인정보 처리방침 — CrackGauge (`com.northfield.crackgauge`)

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, UK  
**연락처:** `maanindersinghsidhu@gmail.com`

## 1. 오프라인 우선 아키텍처
CrackGauge는 균열 폭 비교, 전단 벡터 분류, 구조적 트리아지, 방별 결함 로깅, CSV/텍스트 내보내기를 위해 100% 오프라인으로 작동합니다. 핵심 검사 도구를 사용하는 데 계정이나 로그인이 필요하지 않습니다.

## 2. 카메라 및 로컬 사진 저장
선택 사항인 `CAMERA` 권한은 토치 잠금형 매크로 레티클 오버레이를 구동하며, 로컬 방 검사 로그에 결함 사진 플레이트를 첨부할 수 있게 합니다. 사진은 앱 전용 저장소(`files/photos/`)에 저장되며 자동으로 업로드되지 않습니다.

## 3. 선택적 Pro 기능 (AI 트리아지, 결제 및 클라우드 동기화)
- **Google Play 결제:** 구독 및 평생 이용권은 Google Play 결제(`billing-ktx`)를 통해 직접 처리됩니다. CrackGauge는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.
- **Gemini 2.5 Flash AI 트리아지 (Pro, 옵트인):** 온라인 상태에서 **AI 사진 트리아지**를 명시적으로 탭하면, 선택한 균열 사진 플레이트와 보정된 기하학적 측정값이 Firebase AI Logic을 통해 전송되어 구조화된 트리아지 가이던스를 생성합니다.
- **다기기 클라우드 동기화 (Pro, 옵트인):** 자격 증명 관리자를 통해 Google로 로그인하는 경우, 속성 기록, 결함, 기본 설정 및 AI 트리아지 기록이 `fleet-02-maani` 프로젝트의 `crack-gauge` 데이터베이스 내 비공개 테넌트 잠금 Cloud Firestore 경로(`/users/{uid}/...`)에 동기화됩니다. 언제든지 로그아웃할 수 있습니다.

## 4. 데이터보관 및 삭제
모든 로컬 검사 기록은 앱 내에서 삭제하거나 CrackGauge를 제거하여 삭제할 수 있습니다. 선택적 Cloud Firestore 동기화 기록 삭제를 요청하려면 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.

## 5. 정보성 면책 조항
CrackGauge는 ASHI/ACI 224R 지침에 부합하는 정보성 시각적 트리아지를 제공하며, 공인 전문 구조 기술자(PE)의 구조 검사를 대체할 수 없습니다.
