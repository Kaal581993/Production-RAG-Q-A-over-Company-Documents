import { useQuery } from "@tanstack/react-query";
import { Link } from "@tanstack/react-router";
import { AlertTriangle, WifiOff } from "lucide-react";
import { healthQueryOptions } from "../lib/rag-queries";

const HealthPill = () => {
	const { data, isLoading, isError } = useQuery(healthQueryOptions(30_000));

	if (isLoading) {
		return (
			<Link
				to="/traces"
				className="inline-flex items-center gap-1.5 rounded-full border border-[var(--chip-line)] bg-[var(--chip-bg)] px-2.5 py-1 text-xs font-semibold text-[var(--sea-ink-soft)] no-underline"
				title="Checking backend health..."
			>
				<span className="h-2 w-2 animate-pulse rounded-full bg-[var(--lagoon)]" />
				<span className="hidden sm:inline">Checking</span>
			</Link>
		);
	}

	if (isError || !data) {
		return (
			<Link
				to="/traces"
				className="inline-flex items-center gap-1.5 rounded-full border border-red-500/30 bg-red-500/10 px-2.5 py-1 text-xs font-semibold text-red-600 no-underline transition hover:bg-red-500/15 dark:text-red-300"
				title="Cannot reach /api/health — click to inspect connection"
			>
				<WifiOff className="h-3.5 w-3.5" />
				<span className="hidden sm:inline">Offline</span>
			</Link>
		);
	}

	const isHealthy = data.status.toLowerCase() === "healthy";

	return (
		<Link
			to="/traces"
			className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-xs font-semibold no-underline transition hover:-translate-y-0.5 ${
				isHealthy
					? "border-emerald-500/25 bg-emerald-500/10 text-emerald-700 dark:border-emerald-400/25 dark:text-emerald-300"
					: "border-amber-500/30 bg-amber-500/10 text-amber-700 dark:border-amber-400/30 dark:text-amber-300"
			}`}
			title={`Status: ${data.status} | DB: ${data.database} | Embedding: ${data.embeddingModel}`}
		>
			{isHealthy ? (
				<span className="relative flex h-2 w-2">
					<span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-emerald-400 opacity-75" />
					<span className="relative inline-flex h-2 w-2 rounded-full bg-emerald-500" />
				</span>
			) : (
				<AlertTriangle className="h-3.5 w-3.5" />
			)}
			<span className="hidden sm:inline">
				{isHealthy ? "Healthy" : data.status}
			</span>
		</Link>
	);
};

export default HealthPill;
