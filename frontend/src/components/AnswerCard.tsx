import { Link } from "@tanstack/react-router";
import {
	AlertCircle,
	CheckCircle2,
	Clock,
	FileText,
	GitBranch,
	Shield,
} from "lucide-react";
import { Fragment, useState } from "react";
import type { Citation, QaExchange } from "../lib/types";

interface AnswerCardProps {
	exchange: QaExchange;
}

const renderAnswerWithCitations = (
	answer: string,
	citations: Citation[],
	onSelectRef: (ref: number) => void,
) => {
	const availableRefs = new Set(citations.map((c) => c.ref));
	const parts = answer.split(/(\[\d+\])/g);
	const tokens: Array<{ key: string; text: string; refNum: number | null }> =
		[];

	let offset = 0;
	for (const part of parts) {
		if (part.length === 0) continue;
		const match = /^\[(\d+)\]$/.exec(part);
		const parsedRef = match ? Number.parseInt(match[1], 10) : null;
		const refNum =
			parsedRef !== null && availableRefs.has(parsedRef) ? parsedRef : null;
		tokens.push({
			key: `seg-${offset}-${part.length}`,
			text: part,
			refNum,
		});
		offset += part.length;
	}

	return tokens.map((token) =>
		token.refNum !== null ? (
			<button
				key={token.key}
				type="button"
				onClick={() => onSelectRef(token.refNum as number)}
				className="mx-0.5 inline-flex items-center rounded-md border border-teal-500/25 bg-teal-500/12 px-1.5 py-0.5 font-mono text-[11px] font-bold text-teal-700 transition hover:bg-teal-500/22 dark:border-teal-400/30 dark:bg-teal-400/15 dark:text-teal-300"
				title={`Jump to citation [${token.refNum}]`}
			>
				{token.text}
			</button>
		) : (
			<Fragment key={token.key}>{token.text}</Fragment>
		),
	);
};

const AnswerCard = ({ exchange }: AnswerCardProps) => {
	const { request, response, timestamp, clientLatencyMs } = exchange;
	const [highlightedRef, setHighlightedRef] = useState<number | null>(null);

	const uniqueCitations: Citation[] = [];
	const seen = new Set<string>();
	for (const citation of response.citations ?? []) {
		const key = `${citation.ref}:${citation.chunkId}`;
		if (!seen.has(key)) {
			seen.add(key);
			uniqueCitations.push(citation);
		}
	}

	const handleSelectRef = (ref: number) => {
		setHighlightedRef(ref);
		const el = document.getElementById(`citation-${exchange.id}-${ref}`);
		if (el) {
			el.scrollIntoView({ behavior: "smooth", block: "nearest" });
		}
	};

	const formattedTime = new Date(timestamp).toLocaleTimeString([], {
		hour: "2-digit",
		minute: "2-digit",
	});

	return (
		<article className="island-shell rise-in overflow-hidden rounded-2xl">
			<div className="flex flex-wrap items-start justify-between gap-3 border-b border-[var(--line)] bg-[var(--bg-subtle)]/55 px-5 py-4 sm:px-6">
				<div className="min-w-0 flex-1">
					<div className="mb-1.5 flex flex-wrap items-center gap-2 text-xs text-[var(--sea-ink-soft)]">
						<span className="inline-flex items-center gap-1 rounded-md border border-[var(--chip-line)] bg-[var(--chip-bg)] px-2 py-0.5 font-semibold text-[var(--sea-ink)]">
							<Shield className="h-3 w-3 text-[var(--lagoon-deep)]" />
							{response.userRole || request.userRole}
						</span>
						<span className="inline-flex items-center gap-1 font-mono text-[11px] text-[var(--ink-muted)]">
							<Clock className="h-3 w-3" />
							{formattedTime} &middot; {clientLatencyMs} ms
						</span>
					</div>
					<h3 className="m-0 text-base font-bold tracking-tight text-[var(--sea-ink)] sm:text-[17px]">
						{response.question || request.question}
					</h3>
				</div>

				<div className="flex flex-wrap items-center gap-2">
					<span
						className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-xs font-semibold ${
							response.grounded
								? "border-emerald-500/25 bg-emerald-500/10 text-emerald-700 dark:border-emerald-400/25 dark:text-emerald-300"
								: "border-amber-500/30 bg-amber-500/10 text-amber-700 dark:border-amber-400/30 dark:text-amber-300"
						}`}
					>
						{response.grounded ? (
							<>
								<CheckCircle2 className="h-3.5 w-3.5" />
								Grounded
							</>
						) : (
							<>
								<AlertCircle className="h-3.5 w-3.5" />
								Ungrounded
							</>
						)}
					</span>

					{response.traceId && (
						<Link
							to="/traces"
							search={{ traceId: response.traceId }}
							className="inline-flex items-center gap-1.5 rounded-full border border-[var(--chip-line)] bg-[var(--chip-bg)] px-2.5 py-1 font-mono text-xs font-medium text-[var(--lagoon-deep)] no-underline transition hover:border-[var(--lagoon)]"
							title="Inspect trace in Traces & Health"
						>
							<GitBranch className="h-3.5 w-3.5" />
							{response.traceId}
						</Link>
					)}
				</div>
			</div>

			<div className="px-5 py-5 sm:px-6">
				<div className="prose prose-sm max-w-none whitespace-pre-wrap text-[15px] leading-7 text-[var(--sea-ink)]">
					{response.answer ? (
						renderAnswerWithCitations(
							response.answer,
							uniqueCitations,
							handleSelectRef,
						)
					) : (
						<span className="italic text-[var(--sea-ink-soft)]">
							No answer text returned.
						</span>
					)}
				</div>

				{uniqueCitations.length > 0 && (
					<div className="mt-5 border-t border-[var(--line)] pt-4">
						<p className="island-kicker mb-3 flex items-center gap-1.5">
							<FileText className="h-3.5 w-3.5" />
							Sources ({uniqueCitations.length})
						</p>
						<div className="grid gap-2.5 sm:grid-cols-2">
							{uniqueCitations.map((citation) => {
								const isHighlighted = highlightedRef === citation.ref;
								return (
									<div
										key={`${citation.ref}-${citation.chunkId}`}
										id={`citation-${exchange.id}-${citation.ref}`}
										className={`demo-list-item transition ${
											isHighlighted
												? "border-teal-500 ring-2 ring-teal-500/20 dark:border-teal-400"
												: ""
										}`}
									>
										<div className="mb-1.5 flex items-center justify-between gap-2">
											<span className="inline-flex min-w-0 items-center gap-1.5 text-xs font-bold text-[var(--sea-ink)]">
												<span className="inline-flex h-5 min-w-5 flex-shrink-0 items-center justify-center rounded-md bg-teal-500/15 px-1 font-mono text-[11px] text-teal-700 dark:text-teal-300">
													[{citation.ref}]
												</span>
												<span className="truncate">
													{citation.title || citation.docId}
												</span>
											</span>
											<code className="flex-shrink-0 text-[10px]">
												{citation.docId}
											</code>
										</div>
										<p className="m-0 mb-2 text-xs leading-relaxed text-[var(--sea-ink-soft)]">
											&ldquo;{citation.excerpt}
											{citation.excerpt.length >= 100 ? "..." : ""}&rdquo;
										</p>
										<p className="m-0 font-mono text-[10px] text-[var(--ink-muted)]">
											chunk: {citation.chunkId}
										</p>
									</div>
								);
							})}
						</div>
					</div>
				)}
			</div>
		</article>
	);
};

export default AnswerCard;
