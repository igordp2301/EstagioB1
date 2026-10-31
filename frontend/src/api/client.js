const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080/api";
let authToken = null;

function buildHeaders(token, hasJsonBody = true) {
  const headers = {};

  if (hasJsonBody) {
    headers["Content-Type"] = "application/json";
  }

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  return headers;
}

async function parseResponse(response) {
  const contentType = response.headers.get("content-type") ?? "";
  const body = contentType.includes("application/json")
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const error = new Error(
      typeof body === "string" ? body : body.message || body.detail || "Erro na requisição."
    );
    error.status = response.status;
    error.payload = body;
    throw error;
  }

  return body;
}

export async function apiRequest(path, options = {}) {
  const token = options.token ?? authToken;
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      ...buildHeaders(token, options.body !== undefined),
      ...(options.headers ?? {})
    }
  });

  return parseResponse(response);
}

export function setAuthToken(token) {
  authToken = token ?? null;
}

export { API_URL };
