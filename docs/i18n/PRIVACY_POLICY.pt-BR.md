# Política de Privacidade — ClauseCraft

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  

## 1. Processamento Local
O ClauseCraft foi projetado para analisar contratos, NDAs e declarações de trabalho diretamente no seu dispositivo usando um motor de regras offline e armazenamento local Room/DataStore. A varredura principal, o mapa de calor de riscos de 8 pilares e o simulador de taxas não exigem criação de conta nem conexão com a internet.

## 2. Recursos Opcionais em Nuvem (Pro e Sincronização)
- **Análise de Revisão por IA Multimodal:** Somente quando você aciona explicitamente a análise Pro com Gemini 2.5 Flash AI, o trecho do contrato, PDF ou captura de tela selecionado é transmitido com segurança via HTTPS para o Google Firebase AI Logic para geração do redline.
- **Login Opcional com Google e Sincronização:** Se você optar por entrar via Google Credential Manager, o ClauseCraft autentica contra um inquilino dedicado da Identity Platform (`clausecraft-b1rp2`) e armazena os metadados dos seus contratos sincronizados estritamente no seu caminho de usuário privado (`/users/{uid}/...`) no Cloud Firestore (`clausecraft`).
- **Google Play Billing:** Assinaturas e desbloqueios vitalícios são processados pelo Google Play; a Northfield Software LTD nunca recebe ou armazena números de cartões de pagamento.

## 3. Permissões e Controle de Dados
O ClauseCraft solicita zero permissões sensíveis em tempo de execução (sem câmera, contatos ou permissões amplas de armazenamento). As importações de documentos e imagens usam o Android Storage Access Framework (SAF) e o Photo Picker sem permissão. Você pode excluir acordos salvos dentro do Cofre ou solicitar a exclusão de dados da conta através do [Portal de Privacidade da Northfield](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft).
