import { createFileRoute } from "@tanstack/react-router";

const ENDPOINTS = [
	{
		method: "POST",
		path: "/api/ask",
		handler: "RagController.ask",
		request: "{ question: string, userRole: string }",
		response:
			"{ question, userRole, answer, citations: Citation[], grounded, traceId }",
		notes:
			"Runs permission-filtered hybrid search (pgvector + BM25 RRF) and returns cited, grounded answers.",
	},
	{
		method: "POST",
		path: "/api/documents",
		handler: "RagController.ingest",
		request:
			"{ folderPath: string, department: string, sensitivity: string, allowedRoles: string[] }",
		response: "{ status, documentsLoaded, message }",
		notes:
			"Loads PDF/DOCX/MD/TXT files from folderPath, chunks by headings, embeds, and stores in vector & BM25 indexes.",
	},
	{
		method: "GET",
		path: "/api/health",
		handler: "RagController.health",
		request: "None",
		response: "{ status, database, embeddingModel }",
		notes:
			"Checks backend availability, database connectivity, and embedding model state.",
	},
	{
		method: "GET",
		path: "/api/traces/{traceId}",
		handler: "RagController.getTrace",
		request: "PathVariable: traceId",
		response:
			"{ traceId, question, userRole, answer, stageLatencies, totalLatency }",
		notes: "Retrieves trace details and stage timings for a given trace ID.",
	},
	{
		method: "POST",
		path: "/api/clear",
		handler: "RagController.clear",
		request: "None",
		response: "{ status, documentsLoaded, message }",
		notes: "Endpoint hook for clearing vector and BM25 index state.",
	},
];

const ApiGuidePage = () => {
	return (
		<main className="page-wrap px-4 pb-12 pt-8">
			<section className="island-shell rise-in mb-7 rounded-3xl p-6 sm:p-8">
				<p className="island-kicker m-0 mb-1.5">
					Backend Integration Reference
				</p>
				<h1 className="display-title m-0 mb-2 text-2xl font-extrabold text-[var(--sea-ink)] sm:text-3xl">
					RagController API Mapping
				</h1>
				<p className="m-0 max-w-3xl text-sm leading-relaxed text-[var(--sea-ink-soft)]">
					This TanStack Start + TanStack Router + TanStack Query frontend maps
					directly to every endpoint in <code>RagController.java</code> via
					Vite&apos;s <code>/api</code> proxy (<code>localhost:8080</code>).
				</p>
			</section>

			<section className="demo-table-shell">
				<table className="demo-table text-sm">
					<thead>
						<tr>
							<th>Endpoint</th>
							<th>Controller</th>
							<th>Request Payload</th>
							<th>Response Model</th>
							<th>Behavior</th>
						</tr>
					</thead>
					<tbody>
						{ENDPOINTS.map((ep) => (
							<tr key={ep.path}>
								<td className="whitespace-nowrap font-mono text-xs font-bold">
									<span
										className={`mr-2 inline-flex rounded-md px-1.5 py-0.5 text-[10px] font-bold ${
											ep.method === "POST"
												? "bg-indigo-500/14 text-indigo-700 dark:text-indigo-300"
												: "bg-teal-500/14 text-teal-700 dark:text-teal-300"
										}`}
									>
										{ep.method}
									</span>
									{ep.path}
								</td>
								<td className="whitespace-nowrap font-mono text-xs">
									{ep.handler}
								</td>
								<td className="font-mono text-xs">{ep.request}</td>
								<td className="font-mono text-xs">{ep.response}</td>
								<td className="text-xs leading-relaxed text-[var(--sea-ink-soft)]">
									{ep.notes}
								</td>
							</tr>
						))}
					</tbody>
				</table>
			</section>
		</main>
	);
};

export const Route = createFileRoute("/about")({
	component: ApiGuidePage,
});
