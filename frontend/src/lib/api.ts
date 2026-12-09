import type {
	HealthResponse,
	IngestRequest,
	IngestResponse,
	QaRequest,
	QaResponse,
	TraceResponse,
} from "./types";

const API_BASE_STORAGE_KEY = "rag_api_base_url";

export function getApiBaseUrl(): string {
	if (typeof window !== "undefined") {
		const saved = window.localStorage.getItem(API_BASE_STORAGE_KEY);
		if (saved !== null && saved.trim() !== "") {
			return saved.trim().replace(/\/+$/, "");
		}
	}
	const envBase = import.meta.env.VITE_API_BASE_URL;
	if (typeof envBase === "string" && envBase.trim() !== "") {
		return envBase.trim().replace(/\/+$/, "");
	}
	return "";
}

export function setApiBaseUrl(url: string): void {
	if (typeof window === "undefined") {
		return;
	}
	const normalized = url.trim().replace(/\/+$/, "");
	if (normalized === "") {
		window.localStorage.removeItem(API_BASE_STORAGE_KEY);
	} else {
		window.localStorage.setItem(API_BASE_STORAGE_KEY, normalized);
	}
}

export class ApiError extends Error {
	status: number;
	details?: string[];

	constructor(message: string, status: number, details?: string[]) {
		super(message);
		this.name = "ApiError";
		this.status = status;
		this.details = details;
	}
}

interface MicronautErrorPayload {
	message?: string;
	_embedded?: {
		errors?: Array<{ message?: string; path?: string }>;
	};
}

async function requestJson<T>(path: string, init?: RequestInit): Promise<T> {
	const base = getApiBaseUrl();
	const url = `${base}${path}`;

	let response: Response;
	try {
		response = await fetch(url, {
			...init,
			headers: {
				"Content-Type": "application/json",
				Accept: "application/json",
				...(init?.headers ?? {}),
			},
		});
	} catch (error) {
		const msg =
			error instanceof Error ? error.message : "Network request failed";
		throw new ApiError(
			`Cannot reach RAG backend (${url}): ${msg}. Ensure Micronaut is running on port 8080.`,
			0,
		);
	}

	const text = await response.text();
	let parsed: unknown = null;
	if (text.trim() !== "") {
		try {
			parsed = JSON.parse(text);
		} catch {
			if (!response.ok) {
				throw new ApiError(
					`HTTP ${response.status}: ${text.slice(0, 240)}`,
					response.status,
				);
			}
			throw new ApiError("Invalid JSON response from server", response.status);
		}
	}

	if (!response.ok) {
		const payload = (parsed ?? {}) as MicronautErrorPayload;
		const embeddedErrors = payload._embedded?.errors
			?.map((item) => item.message)
			.filter((m): m is string => Boolean(m));
		const message =
			(embeddedErrors && embeddedErrors.length > 0
				? embeddedErrors.join("; ")
				: payload.message) || `Request failed with status ${response.status}`;
		throw new ApiError(message, response.status, embeddedErrors);
	}

	return parsed as T;
}

export async function askQuestion(payload: QaRequest): Promise<QaResponse> {
	return requestJson<QaResponse>("/api/ask", {
		method: "POST",
		body: JSON.stringify(payload),
	});
}

export async function ingestDocuments(
	payload: IngestRequest,
): Promise<IngestResponse> {
	return requestJson<IngestResponse>("/api/documents", {
		method: "POST",
		body: JSON.stringify(payload),
	});
}

export async function getHealth(): Promise<HealthResponse> {
	return requestJson<HealthResponse>("/api/health", {
		method: "GET",
	});
}

export async function getTrace(traceId: string): Promise<TraceResponse> {
	const encoded = encodeURIComponent(traceId.trim());
	return requestJson<TraceResponse>(`/api/traces/${encoded}`, {
		method: "GET",
	});
}

export async function clearIndex(): Promise<IngestResponse> {
	return requestJson<IngestResponse>("/api/clear", {
		method: "POST",
	});
}
