# Predictive Warranty Claim Engine

Portfolio project: a **Predictive Warranty Validation System** for heavy machinery that applies manufacturing-style warranty rules (age limit + repeat-claim frequency) and produces an explainable risk indicator.

## Architecture (high-level)

- **Backend**: Spring Boot 3.2 (Java 17), Spring Web, Spring Data JPA  
  - Domain: `WarrantyClaim` persisted via JPA
  - Service: `WarrantyService` implements warranty validation rules and risk scoring
  - API: `WarrantyController` exposes claim preview + submission endpoints
- **Database (local dev)**: H2 in-memory (PostgreSQL compatibility mode)
  - Tables auto-created by Hibernate (`spring.jpa.hibernate.ddl-auto=update`)

## Run locally (H2 in-memory)

From `backend/`:

```powershell
.\mvnw.cmd spring-boot:run
```

The app starts on `http://localhost:8080`.

## Run frontend (React + Tailwind)

From `frontend/`:

```powershell
npm install
npm run dev
```

Frontend dev server: `http://localhost:5173`

## H2 Console (view tables in browser)

- **URL**: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:warrantydb`
- **User**: `sa`
- **Password**: *(blank)*

After you submit a claim, you can query the generated table:

```sql
select * from warranty_claims;
```

## API endpoints

Base path: `/api/claims`

- **POST** `/api/claims/validate`  
  Same as preview; validates inputs and returns eligibility/risk **without persisting**.

- **POST** `/api/claims/preview`  
  Validates inputs and returns a real-time eligibility/risk response **without persisting**.

- **POST** `/api/claims`  
  Validates and, if eligible, **persists** the claim and returns the saved record + risk score.
  If rejected, returns `422` with the validation result.

### Request body (preview + submit)

```json
{
  "serialNumber": "SN-10001",
  "partCategory": "ENGINE",
  "purchaseDate": "2025-01-01",
  "claimDate": "2026-04-01"
}
```

### Response (preview)

Returns `eligible`, `highRisk`, `eligibilityStatus` (`GREEN`/`YELLOW`/`RED`), and `riskScore`.

## Warranty rules implemented

- **Age limit**: reject claims when purchase date is more than **24 months** before claim date.
- **High-frequency claims**: flag **high risk** when the serial number already has **≥ 3 prior claims** in the last **6 months** (so a new claim would make it **> 3** in-window).

