import { useQuery, useQueryClient } from "@tanstack/react-query";
import { createFileRoute, useNavigate } from "@tanstack/react-router";
import {
	Activity,
	Clock,
	Cpu,
	Database,
	GitBranch,
	RefreshCw,
	Search,
	Server,
} from "lucide-react";
import { useEffect, useState } from "react";
import { ApiError, getApiBaseUrl, setApiBaseUrl } from "../lib/api";
import {
	healthQueryOptions,
	ragQueryKeys,
	traceQueryOptions,
} from "../lib/rag-queries";
import { loadRecentTraces, type RecentTraceRef } from "../lib/session-store";

interface TracesSearch {
	traceId?: string;
}

const TracesPage = () => {
	const search = Route.useSearch();
	const navigate = useNavigate({ from: Route.fullPath });
	const queryClient = useQueryClient();

	const [traceInput, setTraceInput] = useState(search.traceId ?? "");
	const [recentTraces, setRecentTraces] = useState<RecentTraceRef[]>([]);
	const [apiBaseInput, setApiBaseInput] = useState("");
	const [savedNotice, setSavedNotice] = useState<string | null>(null);

	useEffect(() => {
		setRecentTraces(loadRecentTraces());
		setApiBaseInput(getApiBaseUrl());
	}, []);

	useEffect(() => {
		if (search.traceId !== undefined) {
			setTraceInput(search.traceId);
		}
	}, [search.traceId]);

	const activeTraceId = search.traceId?.trim() ?? "";

	const healthQuery = useQuery(healthQueryOptions(30_000));
	const traceQuery = useQuery(traceQueryOptions(activeTraceId));

	const handleLookup = (e: React.FormEvent) => {
		e.preventDefault();
		const cleaned = traceInput.trim();
		navigate({
			search: cleaned ? { traceId: cleaned } : {},
		});
	};

	const selectTrace = (traceId: string) => {
		setTraceInput(traceId);
		navigate({ search: { traceId } });
	};

	const handleSaveApiBase = (e: React.FormEvent) => {
		e.preventDefault();
		setApiBaseUrl(apiBaseInput);
		queryClient.invalidateQueries({ queryKey: ragQueryKeys.health });
		if (activeTraceId) {
			queryClient.invalidateQueries({
				queryKey: ragQueryKeys.trace(activeTraceId),
			});
		}
		setSavedNotice(
			apiBaseInput.trim()
				? `Using custom API base: ${apiBaseInput.trim()}`
				: "Reset to default Vite proxy (/api -> localhost:8080)",
		);
		setTimeout(() => setSavedNotice(null), 3500);
	};

	const traceStages = Object.entries(traceQuery.data?.stageLatencies ?? {});
	const maxStageMs = traceStages.reduce((max, [, ms]) => Math.max(max, ms), 0);

	const healthError =
		healthQuery.error instanceof ApiError
			? healthQuery.error.message
			: healthQuery.error instanceof Error
				? healthQuery.error.message
				: null;

	const traceError =
		traceQuery.error instanceof ApiError
			? traceQuery.error.message
			: traceQuery.error instanceof Error
				? traceQuery.error.message
				: null;

	return (
		<main className="page-wrap px-4 pb-12 pt-8">
			<section className="island-shell rise-in mb-7 rounded-3xl px-6 py-7 sm:px-8">
				<p className="island-kicker m-0 mb-1.5">
					Observability &amp; Health &middot; GET
					/api/traces/&#123;traceId&#125; &amp; GET /api/health
				</p>
				<h1 className="display-title m-0 mb-2 text-2xl font-extrabold text-[var(--sea-ink)] sm:text-3xl">
					Traces &amp; System Health
				</h1>
				<p className="m-0 max-w-2xl text-sm leading-relaxed text-[var(--sea-ink-soft)]">
					Inspect per-request trace records, stage latency breakdowns, and live
					connectivity to your Micronaut backend, database, and embedding model.
				</p>
			</section>

			<div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_350px]">
				<div className="space-y-6">
					<form onSubmit={handleLookup} className="demo-panel space-y-4">
						<label
							htmlFor="trace-id-input"
							className="flex items-center gap-2 text-sm font-bold text-[var(--sea-ink)]"
						>
							<GitBranch className="h-4 w-4 text-[var(--lagoon-deep)]" />
							Lookup Trace by ID
						</label>

						<div className="flex flex-col gap-2 sm:flex-row">
							<input
								id="trace-id-input"
								type="text"
								className="demo-input font-mono text-sm"
								placeholder="e.g. tr_a1b2c3d4"
								value={traceInput}
								onChange={(e) => setTraceInput(e.target.value)}
							/>
							<button
								type="submit"
								disabled={!traceInput.trim() || traceQuery.isFetching}
								className="demo-button flex-shrink-0"
							>
								<Search className="h-4 w-4" />
								Fetch Trace
							</button>
						</div>

						{recentTraces.length > 0 && (
							<div>
								<p className="m-0 mb-2 text-xs font-semibold text-[var(--ink-muted)]">
									Recent Q&amp;A traces:
								</p>
								<div className="flex flex-wrap gap-1.5">
									{recentTraces.slice(0, 8).map((ref) => {
										const isActive = activeTraceId === ref.traceId;
										return (
											<button
												key={ref.traceId}
												type="button"
												onClick={() => selectTrace(ref.traceId)}
												className={`rounded-lg border px-2.5 py-1 font-mono text-xs font-medium transition ${
													isActive
														? "border-teal-500/40 bg-teal-500/14 text-teal-800 dark:border-teal-400/40 dark:bg-teal-400/15 dark:text-teal-200"
														: "border-[var(--line)] bg-[var(--bg-subtle)] text-[var(--sea-ink-soft)] hover:text-[var(--sea-ink)]"
												}`}
												title={`${ref.userRole}: ${ref.question}`}
											>
												{ref.traceId}
											</button>
										);
									})}
								</div>
							</div>
						)}
					</form>

					{activeTraceId === "" ? (
						<div className="demo-card py-12 text-center">
							<div className="mx-auto mb-3 inline-flex h-10 w-10 items-center justify-center rounded-2xl bg-teal-500/12 text-[var(--lagoon-deep)]">
								<GitBranch className="h-5 w-5" />
							</div>
							<p className="m-0 mb-1 text-sm font-bold text-[var(--sea-ink)]">
								Enter a <code>traceId</code> to inspect a request trace
							</p>
							<p className="m-0 text-xs text-[var(--sea-ink-soft)]">
								Every <code>POST /api/ask</code> answer includes a clickable{" "}
								<code>traceId</code> pill.
							</p>
						</div>
					) : traceQuery.isLoading ? (
						<div className="demo-card py-10 text-center text-sm text-[var(--sea-ink-soft)]">
							Loading trace <code>{activeTraceId}</code>...
						</div>
					) : traceError ? (
						<div className="demo-alert demo-alert-danger text-sm">
							<strong className="block font-bold">
								Failed to load trace {activeTraceId}
							</strong>
							<span>{traceError}</span>
						</div>
					) : traceQuery.data ? (
						<section className="island-shell space-y-5 rounded-2xl p-6">
							<div className="flex flex-wrap items-center justify-between gap-3 border-b border-[var(--line)] pb-4">
								<div>
									<p className="island-kicker m-0 mb-1">Trace Record</p>
									<h2 className="m-0 font-mono text-xl font-bold text-[var(--sea-ink)]">
										{traceQuery.data.traceId}
									</h2>
								</div>
								<div className="flex flex-wrap items-center gap-2">
									{traceQuery.data.userRole && (
										<span className="demo-pill">
											Role: {traceQuery.data.userRole}
										</span>
									)}
									<span className="demo-pill font-mono">
										<Clock className="h-3.5 w-3.5 text-[var(--lagoon-deep)]" />
										{traceQuery.data.totalLatency} ms
									</span>
								</div>
							</div>

							{traceQuery.data.question === null &&
								traceQuery.data.answer === null &&
								traceStages.length === 0 && (
									<div className="demo-alert text-xs leading-relaxed">
										<strong>Placeholder response received:</strong>{" "}
										<code>RagController.getTrace</code> currently returns a
										non-persisted placeholder once <code>finishTrace</code>{" "}
										clears in-memory state in <code>TracingService</code>. When
										persistence is added in Java, question, answer, and stage
										latencies will automatically populate here.
									</div>
								)}

							<div className="grid gap-4 sm:grid-cols-2">
								<div className="demo-list-item">
									<div className="mb-1 text-[11px] font-bold uppercase tracking-wider text-[var(--ink-muted)]">
										Question
									</div>
									<div className="text-sm text-[var(--sea-ink)]">
										{traceQuery.data.question ?? (
											<span className="italic text-[var(--ink-muted)]">
												null (not persisted)
											</span>
										)}
									</div>
								</div>

								<div className="demo-list-item">
									<div className="mb-1 text-[11px] font-bold uppercase tracking-wider text-[var(--ink-muted)]">
										Answer
									</div>
									<div className="text-sm text-[var(--sea-ink)]">
										{traceQuery.data.answer ?? (
											<span className="italic text-[var(--ink-muted)]">
												null (not persisted)
											</span>
										)}
									</div>
								</div>
							</div>

							<div>
								<h3 className="demo-section-title mb-3">
									Stage Latencies ({traceStages.length})
								</h3>
								{traceStages.length === 0 ? (
									<p className="m-0 text-xs text-[var(--ink-muted)]">
										No stage latencies recorded for this trace ID.
									</p>
								) : (
									<div className="demo-table-shell">
										<table className="demo-table text-sm">
											<thead>
												<tr>
													<th>Stage</th>
													<th>Latency</th>
													<th>Share</th>
												</tr>
											</thead>
											<tbody>
												{traceStages.map(([stage, ms]) => {
													const pct =
														maxStageMs > 0
															? Math.max(4, Math.round((ms / maxStageMs) * 100))
															: 0;
													return (
														<tr key={stage}>
															<td className="font-mono text-xs font-semibold">
																{stage}
															</td>
															<td className="font-mono text-xs">{ms} ms</td>
															<td className="w-1/2">
																<div className="h-2 w-full overflow-hidden rounded-full bg-[var(--line)]">
																	<div
																		className="h-full rounded-full bg-gradient-to-r from-teal-500 to-indigo-500"
																		style={{ width: `${pct}%` }}
																	/>
																</div>
															</td>
														</tr>
													);
												})}
											</tbody>
										</table>
									</div>
								)}
							</div>
						</section>
					) : null}
				</div>

				<aside className="space-y-5">
					<div className="demo-card space-y-4">
						<div className="flex items-center justify-between gap-2">
							<div className="flex items-center gap-2">
								<Activity className="h-4 w-4 text-[var(--lagoon-deep)]" />
								<h2 className="demo-section-title">Backend Health</h2>
							</div>
							<button
								type="button"
								onClick={() => healthQuery.refetch()}
								disabled={healthQuery.isFetching}
								className="demo-button demo-button-secondary px-2.5 py-1.5 text-xs"
							>
								<RefreshCw
									className={`h-3.5 w-3.5 ${healthQuery.isFetching ? "animate-spin" : ""}`}
								/>
								Refresh
							</button>
						</div>

						{healthError ? (
							<div className="demo-alert demo-alert-danger text-xs">
								<strong className="block font-bold">Connection Error</strong>
								<span>{healthError}</span>
							</div>
						) : healthQuery.data ? (
							<div className="space-y-2 text-xs">
								<div className="demo-list-item flex items-center justify-between">
									<span className="inline-flex items-center gap-1.5 font-semibold text-[var(--sea-ink-soft)]">
										<Server className="h-3.5 w-3.5" />
										Status
									</span>
									<span className="font-bold uppercase text-emerald-600 dark:text-emerald-400">
										{healthQuery.data.status}
									</span>
								</div>
								<div className="demo-list-item flex items-center justify-between">
									<span className="inline-flex items-center gap-1.5 font-semibold text-[var(--sea-ink-soft)]">
										<Database className="h-3.5 w-3.5" />
										Database
									</span>
									<span className="font-mono font-semibold text-[var(--sea-ink)]">
										{healthQuery.data.database}
									</span>
								</div>
								<div className="demo-list-item flex items-center justify-between">
									<span className="inline-flex items-center gap-1.5 font-semibold text-[var(--sea-ink-soft)]">
										<Cpu className="h-3.5 w-3.5" />
										Embeddings
									</span>
									<span className="font-mono font-semibold text-[var(--sea-ink)]">
										{healthQuery.data.embeddingModel}
									</span>
								</div>
							</div>
						) : (
							<p className="m-0 text-xs text-[var(--ink-muted)]">
								Checking <code>GET /api/health</code>...
							</p>
						)}
					</div>

					<form onSubmit={handleSaveApiBase} className="demo-card space-y-3">
						<h2 className="demo-section-title">API Target Override</h2>
						<p className="m-0 text-xs leading-relaxed text-[var(--sea-ink-soft)]">
							Leave empty to use Vite&apos;s built-in proxy (<code>/api</code>{" "}
							&rarr; <code>localhost:8080</code>). Set an explicit URL only if
							your backend runs elsewhere with CORS enabled.
						</p>
						<input
							type="url"
							className="demo-input font-mono text-xs"
							placeholder="http://localhost:8080"
							value={apiBaseInput}
							onChange={(e) => setApiBaseInput(e.target.value)}
						/>
						<div className="flex gap-2">
							<button type="submit" className="demo-button flex-1 text-xs">
								Save Target
							</button>
							<button
								type="button"
								onClick={() => {
									setApiBaseInput("");
									setApiBaseUrl("");
									queryClient.invalidateQueries({
										queryKey: ragQueryKeys.health,
									});
									setSavedNotice("Reset to Vite proxy (/api)");
									setTimeout(() => setSavedNotice(null), 3000);
								}}
								className="demo-button demo-button-secondary text-xs"
							>
								Reset
							</button>
						</div>
						{savedNotice && (
							<p className="m-0 text-xs font-semibold text-[var(--lagoon-deep)]">
								{savedNotice}
							</p>
						)}
					</form>
				</aside>
			</div>
		</main>
	);
};

export const Route = createFileRoute("/traces")({
	validateSearch: (search: Record<string, unknown>): TracesSearch => ({
		traceId: typeof search.traceId === "string" ? search.traceId : undefined,
	}),
	component: TracesPage,
});
