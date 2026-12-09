import { queryOptions } from "@tanstack/react-query";
import { getHealth, getTrace } from "./api";

export const ragQueryKeys = {
	health: ["rag", "health"] as const,
	trace: (traceId: string) => ["rag", "trace", traceId] as const,
};

export function healthQueryOptions(refetchIntervalMs: number | false = 30_000) {
	return queryOptions({
		queryKey: ragQueryKeys.health,
		queryFn: () => getHealth(),
		refetchInterval: refetchIntervalMs,
		retry: 1,
		staleTime: 10_000,
	});
}

export function traceQueryOptions(traceId: string) {
	return queryOptions({
		queryKey: ragQueryKeys.trace(traceId),
		queryFn: () => getTrace(traceId),
		enabled: traceId.trim().length > 0,
		retry: false,
		staleTime: 30_000,
	});
}
