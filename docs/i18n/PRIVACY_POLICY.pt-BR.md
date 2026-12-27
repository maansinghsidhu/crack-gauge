# Política de Privacidade — CrackGauge (`com.northfield.crackgauge`)

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, Reino Unido  
**Contato:** `maanindersinghsidhu@gmail.com`

## 1. Arquitetura Offline-First
O CrackGauge funciona 100% offline para comparação de largura de trincas, classificação de vetores de cisalhamento, triagem estrutural, registro de defeitos por cômodo e exportações em CSV/texto. Nenhuma conta ou login é necessário para usar as ferramentas principais de inspeção.

## 2. Câmera e Armazenamento Local de Fotos
A permissão opcional `CAMERA` alimenta a sobreposição de retícula macro com tocha e permite anexar placas de fotos de defeitos ao seu registro local de inspeção por cômodo. As fotos são armazenadas no armazenamento privado do aplicativo (`files/photos/`) e nunca são enviadas automaticamente.

## 3. Recursos Pro Opcionais (Triagem de IA, Cobrança e Sincronização em Nuvem)
- **Faturamento do Google Play:** Assinaturas e desbloqueios vitalícios são processados diretamente pelo Google Play Billing (`billing-ktx`). O CrackGauge não coleta nem armazena detalhes de cartões de pagamento.
- **Triagem por IA Gemini 2.5 Flash (Pro, Opt-In):** Quando você toca explicitamente em **Triagem de Fotos por IA** enquanto estiver online, a placa de foto da trinca selecionada e as medições de geometria calibradas são enviadas via Firebase AI Logic para gerar orientações de triagem estruturadas.
- **Sincronización em Nuvem Multidispósito (Pro, Opt-In):** Se você optar por fazer login com o Google via Credential Manager, seus registros de propriedades, defeitos, preferências e histórico de triagem de IA serão sincronizados com seu caminho privado protegido por locatário no Cloud Firestore (`/users/{uid}/...` no banco de dados `crack-gauge` sob o projeto `fleet-02-maani`). Você pode sair a qualquer momento.

## 4. Retenção e Exclusão de Dados
Todos os registros de inspeção local podem ser excluídos dentro do aplicativo ou desinstalando o CrackGauge. Para solicitar a exclusão de registros opcionais de sincronização do Cloud Firestore, envie um e-mail para `maanindersinghsidhu@gmail.com`.

## 5. Aviso Legal Informativo
O CrackGauge fornece triagem visual informativa alinhada às diretrizes ASHI/ACI 224R e não substitui a inspeção estrutural de um Engenheiro Profesional (PE) licenciado.
