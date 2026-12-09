import { useMutation, useQuery } from "@tanstack/react-query";
import { createFileRoute, Link } from "@tanstack/react-router";
import {
	ArrowRight,
	Database,
	FolderUp,
	Loader2,
	Send,
	ShieldCheck,
	Sparkles,
	Trash2,
} from "lucide-react";
import { useEffect, useState } from "react";
import AnswerCard from "../components/AnswerCard";
import { ApiError, askQuestion } from "../lib/api";
import { healthQueryOptions } from "../lib/rag-queries";
import {
	loadQaHistory,
	pushRecentTrace,
	saveQaHistory,
} from "../lib/session-store";
import type { QaExchange } from "../lib/types";

const PRESET_ROLES = [
	"employee",
	"engineering",
	"finance",
	"hr",
	"legal",
	"it",
	"exec",
	"intern",
] as const;

const SAMPLE_QUESTIONS = [
	"What is our travel and meal reimbursement policy?",
	"What were Q3 revenue and operating expenses?",
	"How do I request production database access?",
	"What are the incident response escalation steps?",
];

const AskQaPage = () => {
	const [question, setQuestion] = useState("");
	const [userRole, setUserRole] = useState("engineering");
	const [customRole, setCustomRole] = useState("");
	const [history, setHistory] = useState<QaExchange[]>([]);

	useEffect(() => {
		setHistory(loadQaHistory());
	}, []);

	const healthQuery = useQuery(healthQueryOptions(30_000));

	const effectiveRole = (customRole.trim() || userRole).trim();

	const askMutation = useMutation({
		mutationFn: async (vars: { question: string; userRole: string }) => {
			const started = performance.now();
			const response = await askQuestion(vars);
			const clientLatencyMs = Math.round(performance.now() - started);
			return { request: vars, response, clientLatencyMs };
		},
		onSuccess: ({ request, response, clientLatencyMs }) => {
			const exchange: QaExchange = {
				id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
				timestamp: new Date().toISOString(),
				request,
				response,
				clientLatencyMs,
			};
			setHistory((prev) => {
				const next = [exchange, ...prev];
				saveQaHistory(next);
				return next;
			});
			if (response.traceId) {
				pushRecentTrace({
					traceId: response.traceId,
					question: response.question || request.question,
					userRole: response.userRole || request.userRole,
					grounded: response.grounded,
					timestamp: exchange.timestamp,
				});
			}
			setQuestion("");
		},
	});

	const handleSubmit = (e: React.FormEvent) => {
		e.preventDefault();
		const trimmedQuestion = question.trim();
		if (!trimmedQuestion || !effectiveRole || askMutation.isPending) {
			return;
		}
		askMutation.mutate({
			question: trimmedQuestion,
			userRole: effectiveRole,
		});
	};

	const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
		if (e.key === "Enter" && !e.shiftKey) {
			e.preventDefault();
			const trimmedQuestion = question.trim();
			if (trimmedQuestion && effectiveRole && !askMutation.isPending) {
				askMutation.mutate({
					question: trimmedQuestion,
					userRole: effectiveRole,
				});
			}
		}
	};

	const handleClearHistory = () => {
		setHistory([]);
		saveQaHistory([]);
	};

	const errorMessage =
		askMutation.error instanceof ApiError
			? askMutation.error.message
			: askMutation.error instanceof Error
				? askMutation.error.message
				: null;

	return (
		<main className="page-wrap px-4 pb-12 pt-8">
			<section className="island-shell rise-in relative mb-7 overflow-hidden rounded-3xl px-6 py-7 sm:px-8">
				<div className="pointer-events-none absolute -right-12 -top-16 h-52 w-52 rounded-full bg-[radial-gradient(circle,rgba(20,184,166,0.18),transparent_68%)] dark:bg-[radial-gradient(circle,rgba(45,212,191,0.14),transparent_68%)]" />
				<div className="relative flex flex-col justify-between gap-5 lg:flex-row lg:items-center">
					<div className="space-y-1.5">
						<p className="island-kicker m-0">
							Hybrid Vector + BM25 &middot; POST /api/ask
						</p>
						<h1 className="display-title m-0 text-2xl font-extrabold text-[var(--sea-ink)] sm:text-3xl">
							Ask Company Knowledge
						</h1>
						<p className="m-0 max-w-2xl text-sm leading-relaxed text-[var(--sea-ink-soft)]">
							Permission-filtered retrieval across PDF, DOCX, Markdown, and text
							documents. Every claim links back to its exact document and chunk.
						</p>
					</div>

					<div className="flex flex-wrap gap-2.5">
						<Link
							to="/documents"
							className="demo-button demo-button-secondary px-3.5 py-2 text-xs no-underline"
						>
							<FolderUp className="h-3.5 w-3.5 text-[var(--lagoon-deep)]" />
							Ingest Docs
						</Link>
						<Link
							to="/traces"
							className="demo-button demo-button-secondary px-3.5 py-2 text-xs no-underline"
						>
							<Database className="h-3.5 w-3.5 text-[var(--lagoon-deep)]" />
							{healthQuery.data
								? `DB: ${healthQuery.data.database}`
								: "System Health"}
						</Link>
					</div>
				</div>
			</section>

			<div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_310px]">
				<div className="space-y-6">
					<form onSubmit={handleSubmit} className="demo-panel space-y-4">
						<div className="overflow-hidden rounded-2xl border border-[var(--line-strong)] bg-[var(--bg-elevated)] transition focus-within:border-[var(--lagoon)] focus-within:ring-3 focus-within:ring-teal-500/15 dark:bg-slate-950/60">
							<textarea
								id="qa-question"
								className="w-full resize-y border-0 bg-transparent px-4 pt-3.5 pb-2 text-sm text-[var(--sea-ink)] outline-none placeholder:text-[var(--ink-muted)] sm:text-[15px]"
								placeholder="Ask anything about company policies, finance, HR, or engineering docs... (Enter to send)"
								value={question}
								onChange={(e) => setQuestion(e.target.value)}
								onKeyDown={handleKeyDown}
								rows={3}
							/>

							<div className="flex flex-wrap items-center justify-between gap-2 border-t border-[var(--line)] bg-[var(--bg-subtle)]/60 px-3.5 py-2.5">
								<div className="flex items-center gap-2 text-xs text-[var(--sea-ink-soft)]">
									<span className="inline-flex items-center gap-1 rounded-md border border-[var(--chip-line)] bg-[var(--chip-bg)] px-2 py-0.5 font-semibold text-[var(--sea-ink)]">
										<ShieldCheck className="h-3.5 w-3.5 text-[var(--lagoon-deep)]" />
										{effectiveRole || "no role"}
									</span>
									<span className="hidden font-mono text-[11px] text-[var(--ink-muted)] sm:inline">
										POST /api/ask
									</span>
								</div>

								<button
									type="submit"
									disabled={
										askMutation.isPending || !question.trim() || !effectiveRole
									}
									className="demo-button px-4 py-2 text-xs sm:text-sm"
								>
									{askMutation.isPending ? (
										<>
											<Loader2 className="h-4 w-4 animate-spin" />
											Thinking...
										</>
									) : (
										<>
											<Send className="h-3.5 w-3.5" />
											Ask
										</>
									)}
								</button>
							</div>
						</div>

						<div className="flex flex-wrap items-center gap-1.5">
							<span className="mr-1 text-xs font-semibold text-[var(--ink-muted)]">
								Prompts:
							</span>
							{SAMPLE_QUESTIONS.map((sample) => (
								<button
									key={sample}
									type="button"
									onClick={() => setQuestion(sample)}
									className="rounded-full border border-[var(--line)] bg-[var(--bg-subtle)] px-3 py-1 text-left text-xs text-[var(--sea-ink-soft)] transition hover:border-[var(--lagoon)] hover:text-[var(--sea-ink)]"
								>
									{sample}
								</button>
							))}
						</div>

						{errorMessage && (
							<div className="demo-alert demo-alert-danger text-sm">
								<strong className="block font-bold">Request failed</strong>
								<span>{errorMessage}</span>
							</div>
						)}
					</form>

					<section className="space-y-4">
						<div className="flex items-center justify-between">
							<h2 className="demo-section-title flex items-center gap-2">
								<Sparkles className="h-4 w-4 text-[var(--lagoon-deep)]" />
								Responses ({history.length})
							</h2>
							{history.length > 0 && (
								<button
									type="button"
									onClick={handleClearHistory}
									className="demo-button demo-button-secondary px-3 py-1.5 text-xs"
								>
									<Trash2 className="h-3.5 w-3.5" />
									Clear History
								</button>
							)}
						</div>

						{history.length === 0 ? (
							<div className="demo-card py-12 text-center">
								<div className="mx-auto mb-3 inline-flex h-10 w-10 items-center justify-center rounded-2xl bg-teal-500/12 text-[var(--lagoon-deep)]">
									<Sparkles className="h-5 w-5" />
								</div>
								<p className="m-0 mb-1.5 text-sm font-bold text-[var(--sea-ink)]">
									Ready for your first question
								</p>
								<p className="m-0 mx-auto max-w-md text-xs leading-relaxed text-[var(--sea-ink-soft)]">
									Ingest documents on{" "}
									<Link to="/documents" className="font-semibold">
										Documents
									</Link>
									, choose a role in the sidebar, and submit a question above.
								</p>
							</div>
						) : (
							<div className="space-y-4">
								{history.map((exchange) => (
									<AnswerCard key={exchange.id} exchange={exchange} />
								))}
							</div>
						)}
					</section>
				</div>

				<aside className="space-y-4">
					<div className="demo-card space-y-4">
						<div>
							<p className="island-kicker m-0 mb-1">RBAC Context</p>
							<h2 className="demo-section-title">Active User Role</h2>
							<p className="m-0 mt-1 text-xs leading-relaxed text-[var(--sea-ink-soft)]">
								Sent as <code>userRole</code>. Only chunks marked{" "}
								<code>public</code> or matching <code>allowedRoles</code> are
								retrieved.
							</p>
						</div>

						<div className="flex flex-wrap gap-1.5">
							{PRESET_ROLES.map((role) => {
								const active = customRole.trim() === "" && userRole === role;
								return (
									<button
										key={role}
										type="button"
										onClick={() => {
											setUserRole(role);
											setCustomRole("");
										}}
										className={`rounded-lg border px-2.5 py-1 text-xs font-semibold transition ${
											active
												? "border-teal-500/40 bg-teal-500/14 text-teal-800 dark:border-teal-400/40 dark:bg-teal-400/15 dark:text-teal-200"
												: "border-[var(--line)] bg-[var(--bg-subtle)] text-[var(--sea-ink-soft)] hover:text-[var(--sea-ink)]"
										}`}
									>
										{role}
									</button>
								);
							})}
						</div>

						<div>
							<label
								htmlFor="custom-role"
								className="mb-1.5 block text-xs font-semibold text-[var(--sea-ink-soft)]"
							>
								Custom role override
							</label>
							<input
								id="custom-role"
								type="text"
								className="demo-input text-xs"
								placeholder="e.g. security-auditor"
								value={customRole}
								onChange={(e) => setCustomRole(e.target.value)}
							/>
						</div>
					</div>

					<div className="demo-card space-y-2.5">
						<p className="island-kicker m-0">Quick Flow</p>
						<ol className="m-0 list-decimal space-y-2 pl-4 text-xs leading-relaxed text-[var(--sea-ink-soft)]">
							<li>
								Ingest folder via{" "}
								<Link to="/documents" className="font-semibold">
									Documents
								</Link>
							</li>
							<li>
								Switch roles (e.g. <code>intern</code> vs <code>finance</code>)
								to verify access gating
							</li>
							<li>
								Click any <code>traceId</code> chip to inspect latencies in{" "}
								<Link
									to="/traces"
									className="inline-flex items-center gap-0.5 font-semibold"
								>
									Traces <ArrowRight className="h-3 w-3" />
								</Link>
							</li>
						</ol>
					</div>
				</aside>
			</div>
		</main>
	);
};

export const Route = createFileRoute("/")({ component: AskQaPage });
