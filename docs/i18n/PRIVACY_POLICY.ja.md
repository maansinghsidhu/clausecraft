# プライバシーポリシー — ClauseCraft

**施行日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**所在地:** 89 Queens Head Road, Birmingham, UK  

## 1. ローカルファースト処理
ClauseCraft は、オフラインのルールエンジンとローカルの Room / DataStore ストレージを使用し、お使いのデバイス上で直接契約書、NDA、業務委託仕様書（SOW）を解析するように設計されています。基本スキャン、8項目リスクヒートマップ、スコープクリープ単価シミュレーターの利用に、アカウント作成やインターネット接続は一切不要です。

## 2. 任意のクラウド機能（Pro および同期）
- **マルチモーダル AI レッドライン解析:** お客様が明示的に Pro 版 Gemini 2.5 Flash AI 解析を実行した場合に限り、選択された契約書の抜粋、PDF、またはスクリーンショットが HTTPS 経由で安全に Google Firebase AI Logic へ送信され、レッドライン（修正案）が生成されます。
- **任意の Google ログインおよびクラウド同期:** Google Credential Manager を通じてログインすることを選択した場合、ClauseCraft は専用の Identity Platform テナント（`clausecraft-b1rp2`）に対して認証を行い、同期された契約書メタデータを Cloud Firestore（`clausecraft`）内のユーザー専用プライベートパス（`/users/{uid}/...`）に厳格に保存します。
- **Google Play Billing:** サブスクリプションおよび買い切りアンロックの決済は Google Play によって処理されます。Northfield Software LTD が決済カード番号を受け取ったり保存したりすることはありません。

## 3. 権限とデータ管理
ClauseCraft は機密性の高い実行時権限（カメラ、連絡先、広範なストレージ権限など）を一切要求しません。文書および画像の取り込みには Android Storage Access Framework（SAF）および権限不要の Photo Picker を使用します。保存された案件はアプリ内のボールトから削除でき、アカウントデータの削除は [Northfield プライバシーポータル](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft) からリクエストできます。