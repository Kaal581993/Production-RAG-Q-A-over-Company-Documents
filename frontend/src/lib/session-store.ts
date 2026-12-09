import type { IngestHistoryItem, QaExchange } from "./types";

const QA_HISTORY_KEY = "rag_qa_history_v1";
const INGEST_HISTORY_KEY = "rag_ingest_history_v1";
const RECENT_TRACES_KEY = "rag_recent_traces_v1";

export interface RecentTraceRef {
	traceId: string;
	question: string;
	userRole: string;
	grounded: boolean;
	timestamp: string;
}

function readJson<T>(key: string, fallback: T): T {
	if (typeof window === "undefined") {
		return fallback;
	}
	try {
		const raw = window.localStorage.getItem(key);
		if (!raw) {
			return fallback;
		}
		return JSON.parse(raw) as T;
	} catch {
		return fallback;
	}
}

function writeJson<T>(key: string, value: T): void {
	if (typeof window === "undefined") {
		return;
	}
	try {
		window.localStorage.setItem(key, JSON.stringify(value));
	} catch {
		// Ignore storage quota errors
	}
}

export function loadQaHistory(): QaExchange[] {
	return readJson<QaExchange[]>(QA_HISTORY_KEY, []);
}

export function saveQaHistory(items: QaExchange[]): void {
	writeJson(QA_HISTORY_KEY, items.slice(0, 50));
}

export function loadIngestHistory(): IngestHistoryItem[] {
	return readJson<IngestHistoryItem[]>(INGEST_HISTORY_KEY, []);
}

export function saveIngestHistory(items: IngestHistoryItem[]): void {
	writeJson(INGEST_HISTORY_KEY, items.slice(0, 30));
}

export function loadRecentTraces(): RecentTraceRef[] {
	return readJson<RecentTraceRef[]>(RECENT_TRACES_KEY, []);
}

export function pushRecentTrace(ref: RecentTraceRef): RecentTraceRef[] {
	const existing = loadRecentTraces().filter(
		(item) => item.traceId !== ref.traceId,
	);
	const updated = [ref, ...existing].slice(0, 20);
	writeJson(RECENT_TRACES_KEY, updated);
	return updated;
}
