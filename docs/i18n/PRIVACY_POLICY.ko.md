# 개인정보처리방침 — ClauseCraft

**시행일:** 2026년 12월 27일  
**개발사:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**주소:** 89 Queens Head Road, Birmingham, UK  

## 1. 로컬 우선 처리
ClauseCraft는 오프라인 규칙 엔진과 로컬 Room/DataStore 저장소를 사용하여 기기에서 직접 계약서, NDA 및 작업기술서(SOW)를 분석하도록 설계되었습니다. 핵심 스캔, 8대 리스크 히트맵 및 스코프 크립 단가 시뮬레이터는 계정 생성이나 인터넷 연결 없이 작동합니다.

## 2. 선택적 클라우드 기능 (Pro 및 동기화)
- **멀티모달 AI 수정안(레드라인) 분석:** 사용자가 명시적으로 Pro Gemini 2.5 Flash AI 분석을 실행한 경우에만 선택한 계약서 발췌문, PDF 또는 스크린샷이 수정안 생성을 위해 HTTPS를 통해 Google Firebase AI Logic으로 안전하게 전송됩니다.
- **선택적 Google 로그인 및 클라우드 동기화:** Google Credential Manager를 통해 로그인하기로 선택한 경우, ClauseCraft는 전용 Identity Platform 테넌트(`clausecraft-b1rp2`)에서 인증을 수행하며 동기화된 계약서 메타데이터를 Cloud Firestore(`clausecraft`)의 비공개 사용자 경로(`/users/{uid}/...`) 아래에만 저장합니다.
- **Google Play 결제:** 구독 및 평생 잠금 해제는 Google Play에서 처리하며, Northfield Software LTD는 결제 카드 번호를 수신하거나 저장하지 않습니다.

## 3. 권한 및 데이터 제어
ClauseCraft는 민감한 런타임 권한(카메라, 연락처 또는 광범위한 저장소 권한)을 전혀 요청하지 않습니다. 문서 및 이미지 가져오기는 Android 저장소 액세스 프레임워크(SAF)와 권한이 필요 없는 사진 선택기(Photo Picker)를 사용합니다. 보관함 내에서 저장된 계약을 삭제하거나 [Northfield 개인정보 포털](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft)을 통해 계정 데이터 삭제를 요청할 수 있습니다.