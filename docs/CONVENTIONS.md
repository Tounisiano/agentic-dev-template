# Conventions — Patterns à reproduire

> Ce fichier est la référence des patterns que Claude reproduit à chaque génération de code.
> Un pattern documenté ici = pas de discussion à chaque feature.
> Adaptez chaque section à votre stack réelle.

---

## Principe général

**Copier, ne pas inventer.** Quand une fonctionnalité similaire existe déjà, reproduire son pattern exactement. La cohérence prime sur l'originalité.

---

## [À ADAPTER] Conventions Backend

### Pattern : Endpoint REST

```python
# [Exemple Python/FastAPI — adaptez à votre stack]

@router.post("/ressource", response_model=RessourceOut, status_code=201)
async def creer_ressource(
    body: RessourceCreate,               # schéma d'entrée typé
    db: AsyncSession = Depends(get_db),
    current_user: User = Depends(get_current_user),
) -> RessourceOut:
    # Router = orchestration uniquement. Zéro logique métier ici.
    result = await ressource_service.creer(db, body, current_user.id)
    return result
```

**Règles** :
- Toujours un `response_model` typé — jamais retourner un objet ORM brut
- Toujours une dépendance d'auth explicite (`get_current_user` ou `get_admin_user`)
- La logique métier va dans `services/`, pas dans le router

---

### Pattern : Service

```python
# services/ressource_service.py

async def creer(
    db: AsyncSession,
    data: RessourceCreate,
    user_id: str,
) -> RessourceOut:
    # Logique métier ici — ignorant de HTTP
    existing = await db.execute(
        select(Ressource).where(Ressource.nom == data.nom, Ressource.user_id == user_id)
    )
    if existing.scalar_one_or_none():
        raise HTTPException(409, "Une ressource avec ce nom existe déjà")

    ressource = Ressource(id=str(uuid.uuid4()), user_id=user_id, **data.model_dump())
    db.add(ressource)
    await db.commit()
    await db.refresh(ressource)
    return RessourceOut.model_validate(ressource)
```

---

### Pattern : Schéma Pydantic

```python
# schemas.py

class RessourceCreate(BaseModel):
    nom: str = Field(..., min_length=1, max_length=100)
    description: str | None = None

class RessourceOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)
    id: str
    nom: str
    description: str | None
    created_at: datetime
```

---

### Pattern : Test d'endpoint

```python
# tests/test_ressource.py

@pytest.mark.asyncio
async def test_creer_ressource(client: AsyncClient, auth_headers: dict):
    response = await client.post(
        "/api/ressource",
        json={"nom": "Ma ressource"},
        headers=auth_headers,
    )
    assert response.status_code == 201
    data = response.json()
    assert data["nom"] == "Ma ressource"
    assert "id" in data

@pytest.mark.asyncio
async def test_creer_ressource_requires_auth(client: AsyncClient):
    response = await client.post("/api/ressource", json={"nom": "test"})
    assert response.status_code == 401

@pytest.mark.asyncio
async def test_creer_ressource_duplicate(client: AsyncClient, auth_headers: dict):
    await client.post("/api/ressource", json={"nom": "doublon"}, headers=auth_headers)
    response = await client.post("/api/ressource", json={"nom": "doublon"}, headers=auth_headers)
    assert response.status_code == 409
```

---

## [À ADAPTER] Conventions Frontend — Architecture feature-based

### Principe de découpage

| Dossier | Ce qu'on y met | Ce qu'on n'y met PAS |
|---------|---------------|----------------------|
| `features/<domaine>/` | Tout ce qui est spécifique au domaine | Composants réutilisés ailleurs |
| `shared/ui/` | Composants génériques (Button, Modal…) | Logique métier |
| `shared/api/` | Client HTTP, intercepteurs, gestion token | Endpoints spécifiques à un domaine |
| `app/` | Routing racine, providers globaux | Logique métier |

**Règle d'import** : `features/A` → `shared/` ✅ | `features/A` → `features/B` ❌

---

### Pattern : Hook de domaine

```typescript
// features/invoices/hooks/useInvoices.ts

export function useInvoices() {
  const [invoices, setInvoices] = useState<Invoice[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    invoiceApi.list()
      .then(setInvoices)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  return { invoices, loading, error }
}
```

**Règles** :
- Le hook isole toute la logique async — la page ne connaît pas `fetch`
- Un hook par domaine, pas un hook global fourre-tout
- Nommage : `use<Domaine>` → `useInvoices`, `useAuth`, `useDashboard`

---

### Pattern : Service de domaine

```typescript
// features/invoices/services/invoiceApi.ts
import { apiClient } from '@/shared/api/client'
import type { Invoice, InvoiceCreate } from '../types'

export const invoiceApi = {
  list: (): Promise<Invoice[]> =>
    apiClient.get('/invoices'),

  create: (data: InvoiceCreate): Promise<Invoice> =>
    apiClient.post('/invoices', data),

  delete: (id: string): Promise<void> =>
    apiClient.delete(`/invoices/${id}`),
}
```

---

### Pattern : Client HTTP partagé

```typescript
// shared/api/client.ts
const BASE_URL = import.meta.env.VITE_API_URL

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const token = localStorage.getItem('token')
  const res = await fetch(`${BASE_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options?.headers,
    },
  })
  if (!res.ok) {
    const body = await res.json().catch(() => ({}))
    throw new ApiError(res.status, body)
  }
  return res.json()
}

export const apiClient = {
  get: <T>(path: string) => request<T>(path),
  post: <T>(path: string, body: unknown) =>
    request<T>(path, { method: 'POST', body: JSON.stringify(body) }),
  delete: <T>(path: string) => request<T>(path, { method: 'DELETE' }),
}
```

---

### Pattern : Appel API

```typescript
// services/api.ts — centraliser tous les appels

export const ressourceApi = {
  async list(): Promise<Ressource[]> {
    const res = await fetch('/api/ressource', {
      headers: { Authorization: `Bearer ${getToken()}` },
    })
    if (!res.ok) throw new ApiError(res.status, await res.json())
    return res.json()
  },

  async create(data: RessourceCreate): Promise<Ressource> {
    const res = await fetch('/api/ressource', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${getToken()}`,
      },
      body: JSON.stringify(data),
    })
    if (!res.ok) throw new ApiError(res.status, await res.json())
    return res.json()
  },
}
```

---

### Pattern : Composant avec état

```typescript
// pages/Ressources.tsx

export default function Ressources() {
  const [items, setItems] = useState<Ressource[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    ressourceApi.list()
      .then(setItems)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  if (loading) return <Spinner />
  if (error) return <ErrorMessage message={error} />

  return (
    <div>
      {items.map(item => <RessourceCard key={item.id} item={item} />)}
    </div>
  )
}
```

---

## Conventions de nommage

| Élément | Convention | Exemple |
|---------|-----------|---------|
| Fichiers Python | `snake_case` | `user_service.py` |
| Fichiers TS/JS | `kebab-case` ou `PascalCase` | `user-service.ts`, `UserCard.tsx` |
| Variables/fonctions | `camelCase` (JS) / `snake_case` (Py) | `getUserById` / `get_user_by_id` |
| Constantes | `UPPER_SNAKE_CASE` | `MAX_RETRY_COUNT` |
| Classes | `PascalCase` | `UserService` |
| Tables DB | `snake_case` pluriel | `user_sessions` |
| Endpoints | `/kebab-case` | `/api/user-sessions` |

---

## Conventions de commits

Format : `type(scope): description courte`

| Type | Usage |
|------|-------|
| `feat` | Nouvelle fonctionnalité |
| `fix` | Correction de bug |
| `docs` | Documentation uniquement |
| `refactor` | Refactoring sans changement de comportement |
| `test` | Ajout ou modification de tests |
| `ci` | Pipeline CI/CD |
| `chore` | Tâches de maintenance |

Exemples :
```
feat(auth): ajout connexion OAuth2 Google
fix(api): 500 sur /users quand email est null
docs(design): mise à jour diagramme architecture
test(orders): couverture cas de doublon de commande
```

---

## Ce qu'il ne faut JAMAIS faire

```python
# ❌ Secret en dur
API_KEY = "sk-prod-xyz123"

# ❌ Fallback sur un secret
SECRET = os.environ.get("JWT_SECRET", "development-secret")

# ❌ Requête SQL par concaténation
query = f"SELECT * FROM users WHERE email = '{email}'"

# ❌ Retourner un ORM brut
return db.query(User).first()  # expose tous les champs, y compris password_hash

# ❌ Logique métier dans un router
@router.post("/orders")
async def create_order(body: OrderCreate, db: Session = Depends(get_db)):
    # 50 lignes de logique métier ici ← FAUX
```
