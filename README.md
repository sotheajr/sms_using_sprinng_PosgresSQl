# ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System - SMS)
### ភាសាខ្មែរ (Khmer UI) - បញ្ចប់ពេញលេញទាំង ១៦ ជំហាន (Complete 16 of 16 Steps)

ប្រព័ន្ធគ្រប់គ្រងសាលារៀនកម្រិតសហគ្រាស (Enterprise School Management System) អភិវឌ្ឍឡើងតាមស្ថាបត្យកម្ម Monorepo ជាមួយ **Spring Boot 3.3.5 (Java 21/26)**, **Oracle Database 23ai Free**, និង **React 18 (Vite + TypeScript + Tailwind CSS)**។ ប្រព័ន្ធត្រូវបានរៀបចំយ៉ាងហ្មត់ចត់ស្របតាមស្តង់ដារអប់រំ និងរដ្ឋបាលនៃព្រះរាជាណាចក្រកម្ពុជា ជាមួយចំណុចប្រទាក់ជាភាសាខ្មែរ ១០០% ព្រមទាំងប្រព័ន្ធសុវត្ថិភាព និងប្រសិទ្ធភាពខ្ពស់។

---

## ១. ស្ថាបត្យកម្មប្រព័ន្ធ (System Architecture)

```
                       ┌─────────────────────────────────────────┐
                       │          Nginx Reverse Proxy            │
                       │           (Port 80 / Docker)            │
                       └──────────────────┬──────────────────────┘
                                          │
                  ┌───────────────────────┴───────────────────────┐
                  ▼                                               ▼
     ┌────────────────────────┐                     ┌───────────────────────────┐
     │ React 18 SPA Frontend  │                     │ Spring Boot 3.3.5 Backend │
     │  (Vite + Tailwind CSS) │                     │    (REST API, Port 8080)  │
     └────────────────────────┘                     └─────────────┬─────────────┘
                                                                  │
                                                                  ▼
                                                    ┌───────────────────────────┐
                                                    │   Oracle Database 23ai    │
                                                    │  (Flyway V1-V16, PDB1)    │
                                                    └───────────────────────────┘
```

---

## ២. បញ្ជីគណនីគំរូក្នុងប្រព័ន្ធ (Default Seed Accounts)

គណនីទាំងអស់អនុលោមតាមគោលការណ៍សុវត្ថិភាពលេខសម្ងាត់ថ្មី (Password Policy: $\ge 8$ តួអក្សរ មានអក្សរធំ អក្សរតូច លេខ និងនិមិត្តសញ្ញា)៖

| ឈ្មោះគណនី (Username) | លេខសម្ងាត់ (Password) | តួនាទី (Role) | ការពិពណ៌នា & សិទ្ធិប្រើប្រាស់ |
|:---|:---|:---|:---|
| **developer** | `Developer@123` | `DEVELOPER` | សិទ្ធិគ្រប់គ្រងកម្រិតខ្ពស់បំផុត, មើល Audit Logs, Health, Errors, Settings |
| **director** | `Director@123` | `SCHOOL_DIRECTOR` | នាយកសាលា, អនុម័ត និងចាក់សោពិន្ទុ, អនុម័តការឡើងថ្នាក់, មើល Dashboard រួម |
| **admin** | `Admin@123` | `ACADEMIC_ADMIN` | ប្រធានសិក្សាធិការ, រៀបចំរចនាសម្ព័ន្ធសាលា, ថ្នាក់រៀន, កាលវិភាគ, ចុះឈ្មោះសិស្ស |
| **teacher.chenda** | `Teacher@123` | `TEACHER` | គ្រូបង្រៀនគណិតវិទ្យា, ចុះវត្តមានថ្នាក់ខ្លួនឯង, បញ្ចូលពិន្ទុ, សៀវភៅតាមដាន |
| **cashier1** | `Cashier@123` | `CASHIER` | បេឡាធិការ, ចេញវិក្កយបត្រ, ទទួលការបង់ប្រាក់, ចេញបង្កាន់ដៃ, លក់តាម POS |

---

## ៣. អថេរបរិស្ថាន (Environment Variables)

| អថេរ (Variable) | លំនាំដើម (Default) | ការពិពណ៌នា (Description) |
|:---|:---|:---|
| `DB_USERNAME` | `SMS_USER` | ឈ្មោះអ្នកប្រើប្រាស់ Schema លើ Oracle Database |
| `DB_PASSWORD` | `sms123` | លេខសម្ងាត់សម្រាប់ភ្ជាប់ទៅកាន់ Database |
| `DB_PORT` | `1521` | Port របស់ Oracle Listener (FREEPDB1) |
| `JWT_SECRET` | *(64-hex key)* | សោសម្ងាត់កម្រិត 256-bit សម្រាប់ចុះហត្ថលេខាលើ JWT Token |
| `CORS_ALLOWED_ORIGINS`| `http://localhost,http://localhost:80` | បញ្ជី URL ដែលអនុញ្ញាតឱ្យហៅ API (CORS Whitelist) |
| `FILE_UPLOAD_DIR` | `/app/uploads` | ទីតាំងរក្សាទុករូបថត និងឯកសារភ្ជាប់លើ Server (Max 5MB/file) |
| `PORT` | `80` | Port សម្រាប់ដំណើរការ Nginx Frontend ក្នុង Docker |

---

## ៤. របៀបដំណើរការ (Getting Started & Deployment)

### ក. ដំណើរការតាមរយៈ Production Docker Compose (One-Click Deploy)
ដើម្បីដំណើរការប្រព័ន្ធទាំងស្រុងពីសូន្យ (Oracle 23ai + Backend + Frontend/Nginx)៖

```bash
# ១. ចម្លងឯកសារកំណត់បរិស្ថានផលិតកម្ម
cp .env.prod.example .env.prod

# ២. បង្កើត និងដំណើរការកុងតឺន័រទាំងអស់
docker compose -f docker-compose.prod.yml --env-file .env.prod up --build -d

# ៣. ពិនិត្យមើលស្ថានភាពដំណើរការ
docker compose -f docker-compose.prod.yml ps
```
- ច្រកចូលកម្មវិធី (Frontend): `http://localhost`
- ច្រកចូលឯកសារ API (Swagger UI): `http://localhost/swagger-ui/index.html` ឬ `http://localhost:8080/swagger-ui.html`
- OpenAPI Specification JSON: `http://localhost/v3/api-docs`

---

### ខ. ដំណើរការក្នុងដំណាក់កាលអភិវឌ្ឍន៍ (Local Development)
1. **មូលដ្ឋានទិន្នន័យ (Oracle 23ai):**
   - ត្រូវប្រាកដថា Oracle Database កំពុងដំណើរការលើ `localhost:1521/FREEPDB1` (User: `SMS_USER` / Password: `sms123`)។
2. **Backend (Spring Boot):**
   ```bash
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
3. **Frontend (Vite Dev Server):**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   - ចូលទៅកាន់ `http://localhost:5173`

---

## ៥. ការបម្រុងទុក និងស្តារទិន្នន័យ (Oracle Data Pump Backup & Restore)

ប្រព័ន្ធភ្ជាប់មកជាមួយស្គ្រីបស្តង់ដារ Oracle Data Pump (`expdp` / `impdp`) ៖

### ការបម្រុងទុកទិន្នន័យ (Backup):
```bash
bash scripts/backup_oracle.sh
```
*ឯកសារបម្រុងទុក `.dmp` និង `.log` នឹងត្រូវបានរក្សាទុកដោយស្វ័យប្រវត្តិក្នងថត `./backups/` ជាមួយ Timestamp ជាក់លាក់។*

### ការស្តារទិន្នន័យឡើងវិញ (Restore):
```bash
bash scripts/restore_oracle.sh ./backups/sms_backup_YYYYMMDD_HHMMSS.dmp
```

---

## ៦. ដំណើរការតេស្ត និងការផ្ទៀងផ្ទាត់ (Test Suites)

ប្រព័ន្ធមានកញ្ចប់តេស្តស្វ័យប្រវត្តិគ្រប់ជ្រុងជ្រោយ (142+ Unit & Integration Tests, 100% Pass)៖
- **Key Rules Unit Tests (`KeyRulesUnitTest.java`):**
  1. *Timetable Conflict Check:* ទប់ស្កាត់ការជាន់ម៉ោងគ្រូបង្រៀន និងបន្ទប់រៀន។
  2. *Rank with Ties:* សិស្សពិន្ទុស្មើគ្នាទទួលបានចំណាត់ថ្នាក់ដូចគ្នា (Olympic Ranking)។
  3. *Invoice/Payment Balance:* ទប់ស្កាត់ការបង់ប្រាក់លើសសមតុល្យខ្វះ, គាំទ្រការបង់រំលស់ (Partial Payment)។
  4. *Stock Transaction:* កាត់ស្តុកភ្លាមៗក្នុង Transaction តែមួយ និងទប់ស្កាត់មិនឱ្យស្តុកអវិជ្ជមាន។
  5. *Promotion Decision:* គណនាឡើងថ្នាក់ស្វ័យប្រវត្តិតាម pass mark (PROMOTE, RETAIN, GRADUATE)។
- **Security Role Matrix Tests (`RoleSecurityMatrixTest.java`):** ផ្ទៀងផ្ទាត់ថា Endpoint នីមួយៗបដិសេធ (403 Forbidden) ចំពោះ Role ដែលគ្មានសិទ្ធិ។
- **Live Integration Tests (`FullFlowLiveIntegrationTest.java`):** ផ្ទៀងផ្ទាត់លំហូរពេញលេញពី Login -> Token -> Dashboard Summary -> Health Check។

ដំណើរការតេស្តតាមរយៈ Maven:
```bash
cd backend
.\mvnw.cmd test
```

---

## ៧. ឯកសារជំនួយបន្ថែម (Documentation)
- **គំនូសបំព្រួញទំនាក់ទំនងទិន្នន័យ (ERD):** [docs/ERD.md](docs/ERD.md)
- **សៀវភៅណែនាំអ្នកប្រើប្រាស់តាមតួនាទី (Khmer User Manual):** [docs/USER_MANUAL_KM.md](docs/USER_MANUAL_KM.md)
- **កំណត់ត្រាជំហានអភិវឌ្ឍន៍ទាំង ១៦:** [walkthrough.md](walkthrough.md)
