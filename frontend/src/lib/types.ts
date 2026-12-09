export interface QaRequest {
	question: string;
	userRole: string;
}

export interface Citation {
	ref: number;
	docId: string;
	title: string;
	chunkId: string;
	excerpt: string;
}

export interface QaResponse {
	question: string;
	userRole: string;
	answer: string | null;
	citations: Citation[];
	grounded: boolean;
	traceId: string | null;
}

export interface IngestRequest {
	folderPath: string;
	department: string;
	sensitivity: string;
	allowedRoles: string[];
}

export interface IngestResponse {
	status: string;
	documentsLoaded: number;
	message: string;
}

export interface HealthResponse {
	status: string;
	database: string;
	embeddingModel: string;
}

export interface TraceResponse {
	traceId: string;
	question: string | null;
	userRole: string | null;
	answer: string | null;
	stageLatencies: Record<string, number>;
	totalLatency: number;
}

export interface QaExchange {
	id: string;
	timestamp: string;
	request: QaRequest;
	response: QaResponse;
	clientLatencyMs: number;
}

export interface IngestHistoryItem {
	id: string;
	timestamp: string;
	request: IngestRequest;
	response: IngestResponse;
}
