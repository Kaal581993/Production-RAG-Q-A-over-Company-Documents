import { useMutation } from "@tanstack/react-query";
import { createFileRoute } from "@tanstack/react-router";
import {
	AlertTriangle,
	CheckCircle2,
	FolderInput,
	Loader2,
	Plus,
	ShieldAlert,
	Trash2,
	UploadCloud,
	X,
} from "lucide-react";
import { useEffect, useState } from "react";
import { ApiError, clearIndex, ingestDocuments } from "../lib/api";
import { loadIngestHistory, saveIngestHistory } from "../lib/session-store";
import type { IngestHistoryItem, IngestRequest } from "../lib/types";

const DEPARTMENTS = [
	"Engineering",
	"Finance",
	"HR",
	"Legal",
	"IT",
	"Operations",
	"General",
] as const;

const SENSITIVITY_LEVELS = [
	{
		value: "public",
		label: "public",
		dotClass: "bg-emerald-500",
		hint: "Readable by all roles regardless of allowedRoles",
	},
	{
		value: "internal",
		label: "internal",
		dotClass: "bg-sky-500",
		hint: "Restricted to listed allowedRoles",
	},
	{
		value: "confidential",
		label: "confidential",
		dotClass: "bg-amber-500",
		hint: "Sensitive internal docs for listed roles",
	},
	{
		value: "restricted",
		label: "restricted",
		dotClass: "bg-rose-500",
		hint: "Most restrictive (matches backend default)",
	},
] as const;

const ROLE_PRESETS = [
	"employee",
	"engineering",
	"finance",
	"hr",
	"legal",
	"it",
	"exec",
	"intern",
] as const;

const DocumentsPage = () => {
	const [folderPath, setFolderPath] = useState("");
	const [department, setDepartment] = useState("Engineering");
	const [customDepartment, setCustomDepartment] = useState("");
	const [sensitivity, setSensitivity] = useState("restricted");
	const [allowedRoles, setAllowedRoles] = useState<string[]>(["engineering"]);
	const [newRoleInput, setNewRoleInput] = useState("");
	const [confirmClear, setConfirmClear] = useState(false);
	const [history, setHistory] = useState<IngestHistoryItem[]>([]);

	useEffect(() => {
		setHistory(loadIngestHistory());
	}, []);

	const effectiveDepartment = (customDepartment.trim() || department).trim();

	const ingestMutation = useMutation({
		mutationFn: (payload: IngestRequest) => ingestDocuments(payload),
		onSuccess: (response, request) => {
			const item: IngestHistoryItem = {
				id: `${Date.now()}-${Math.random().toString(36).slice(2, 7)}`,
				timestamp: new Date().toISOString(),
				request,
				response,
			};
			setHistory((prev) => {
				const next = [item, ...prev];
				saveIngestHistory(next);
				return next;
			});
		},
	});

	const clearMutation = useMutation({
		mutationFn: () => clearIndex(),
		onSettled: () => {
			setConfirmClear(false);
		},
	});

	const toggleRole = (role: string) => {
		setAllowedRoles((prev) =>
			prev.includes(role) ? prev.filter((r) => r !== role) : [...prev, role],
		);
	};

	const handleAddCustomRole = () => {
		const trimmed = newRoleInput.trim();
		if (!trimmed) return;
		if (!allowedRoles.includes(trimmed)) {
			setAllowedRoles((prev) => [...prev, trimmed]);
		}
		setNewRoleInput("");
	};

	const handleSubmit = (e: React.FormEvent) => {
		e.preventDefault();
		if (
			!folderPath.trim() ||
			!effectiveDepartment ||
			!sensitivity.trim() ||
			ingestMutation.isPending
		) {
			return;
		}
		ingestMutation.mutate({
			folderPath: folderPath.trim(),
			department: effectiveDepartment,
			sensitivity: sensitivity.trim(),
			allowedRoles,
		});
	};

	const ingestError =
		ingestMutation.error instanceof ApiError
			? ingestMutation.error.message
			: ingestMutation.error instanceof Error
				? ingestMutation.error.message
				: null;

	const clearError =
		clearMutation.error instanceof ApiError
			? clearMutation.error.message
			: clearMutation.error instanceof Error
				? clearMutation.error.message
				: null;

	return (
		<main className="page-wrap px-4 pb-12 pt-8">
			<section className="island-shell rise-in mb-7 rounded-3xl px-6 py-7 sm:px-8">
				<p className="island-kicker m-0 mb-1.5">
					Ingestion &amp; Access Metadata &middot; POST /api/documents &amp;
					POST /api/clear
				</p>
				<h1 className="display-title m-0 mb-2 text-2xl font-extrabold text-[var(--sea-ink)] sm:text-3xl">
					Document Pipeline
				</h1>
				<p className="m-0 max-w-2xl text-sm leading-relaxed text-[var(--sea-ink-soft)]">
					Index a server-side folder of <code>.pdf</code>, <code>.docx</code>,{" "}
					<code>.md</code>, and <code>.txt</code> files into pgvector and Lucene
					BM25 with department, sensitivity, and role permissions.
				</p>
			</section>

			<div className="grid gap-6 lg:grid-cols-[minmax(0,1fr)_340px]">
				<form onSubmit={handleSubmit} className="demo-panel space-y-5">
					<div>
						<label
							htmlFor="folder-path"
							className="mb-1.5 flex items-center gap-2 text-sm font-bold text-[var(--sea-ink)]"
						>
							<FolderInput className="h-4 w-4 text-[var(--lagoon-deep)]" />
							Server Folder Path
						</label>
						<input
							id="folder-path"
							type="text"
							required
							className="demo-input font-mono text-sm"
							placeholder="/home/kaal/Desktop/Projects/companay-doc-production-rag/docs"
							value={folderPath}
							onChange={(e) => setFolderPath(e.target.value)}
						/>
						<p className="m-0 mt-1.5 text-xs text-[var(--ink-muted)]">
							Path on the Micronaut server filesystem. Nested directories are
							walked recursively.
						</p>
					</div>

					<div className="grid gap-4 sm:grid-cols-2">
						<div>
							<label
								htmlFor="department-select"
								className="mb-1.5 block text-sm font-bold text-[var(--sea-ink)]"
							>
								Department
							</label>
							<select
								id="department-select"
								className="demo-select text-sm"
								value={department}
								onChange={(e) => setDepartment(e.target.value)}
							>
								{DEPARTMENTS.map((dept) => (
									<option key={dept} value={dept}>
										{dept}
									</option>
								))}
							</select>
						</div>

						<div>
							<label
								htmlFor="custom-department"
								className="mb-1.5 block text-sm font-bold text-[var(--sea-ink)]"
							>
								Custom Department
							</label>
							<input
								id="custom-department"
								type="text"
								className="demo-input text-sm"
								placeholder="Optional override"
								value={customDepartment}
								onChange={(e) => setCustomDepartment(e.target.value)}
							/>
						</div>
					</div>

					<div>
						<span className="mb-2 block text-sm font-bold text-[var(--sea-ink)]">
							Sensitivity Level
						</span>
						<div className="grid gap-2.5 sm:grid-cols-2">
							{SENSITIVITY_LEVELS.map((item) => {
								const selected = sensitivity === item.value;
								return (
									<button
										key={item.value}
										type="button"
										onClick={() => setSensitivity(item.value)}
										className={`rounded-xl border p-3.5 text-left transition ${
											selected
												? "border-teal-500/45 bg-teal-500/10 ring-2 ring-teal-500/15 dark:border-teal-400/45 dark:bg-teal-400/10"
												: "border-[var(--line)] bg-[var(--bg-subtle)] hover:border-[var(--line-strong)]"
										}`}
									>
										<div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wide text-[var(--sea-ink)]">
											<span
												className={`h-2 w-2 rounded-full ${item.dotClass}`}
											/>
											{item.label}
										</div>
										<div className="mt-1 text-xs text-[var(--sea-ink-soft)]">
											{item.hint}
										</div>
									</button>
								);
							})}
						</div>
					</div>

					<div>
						<div className="mb-2 flex items-center justify-between gap-2">
							<span className="text-sm font-bold text-[var(--sea-ink)]">
								Allowed Roles ({allowedRoles.length})
							</span>
							{allowedRoles.length > 0 && (
								<button
									type="button"
									onClick={() => setAllowedRoles([])}
									className="text-xs font-semibold text-[var(--sea-ink-soft)] hover:text-[var(--sea-ink)]"
								>
									Clear all
								</button>
							)}
						</div>

						<div className="mb-3 flex flex-wrap gap-1.5">
							{ROLE_PRESETS.map((role) => {
								const active = allowedRoles.includes(role);
								return (
									<button
										key={role}
										type="button"
										onClick={() => toggleRole(role)}
										className={`rounded-lg border px-2.5 py-1 text-xs font-semibold transition ${
											active
												? "border-teal-500/40 bg-teal-500/14 text-teal-800 dark:border-teal-400/40 dark:bg-teal-400/15 dark:text-teal-200"
												: "border-[var(--line)] bg-[var(--bg-subtle)] text-[var(--sea-ink-soft)] hover:text-[var(--sea-ink)]"
										}`}
									>
										{active ? `✓ ${role}` : `+ ${role}`}
									</button>
								);
							})}
						</div>

						<div className="flex gap-2">
							<input
								type="text"
								className="demo-input text-sm"
								placeholder="Add custom role (e.g. contractor)"
								value={newRoleInput}
								onChange={(e) => setNewRoleInput(e.target.value)}
								onKeyDown={(e) => {
									if (e.key === "Enter") {
										e.preventDefault();
										handleAddCustomRole();
									}
								}}
							/>
							<button
								type="button"
								onClick={handleAddCustomRole}
								className="demo-button demo-button-secondary flex-shrink-0"
							>
								<Plus className="h-4 w-4" />
								Add
							</button>
						</div>

						{allowedRoles.length > 0 && (
							<div className="mt-2.5 flex flex-wrap gap-1.5">
								{allowedRoles.map((role) => (
									<span key={role} className="demo-pill">
										{role}
										<button
											type="button"
											onClick={() => toggleRole(role)}
											aria-label={`Remove role ${role}`}
											className="ml-0.5 text-[var(--sea-ink-soft)] hover:text-[var(--sea-ink)]"
										>
											<X className="h-3 w-3" />
										</button>
									</span>
								))}
							</div>
						)}
					</div>

					{ingestError && (
						<div className="demo-alert demo-alert-danger text-sm">
							<strong className="block font-bold">HTTP Error</strong>
							<span>{ingestError}</span>
						</div>
					)}

					{ingestMutation.data && (
						<div
							className={`demo-alert text-sm ${
								ingestMutation.data.status === "error"
									? "demo-alert-danger"
									: "border-emerald-500/30 bg-emerald-500/10"
							}`}
						>
							<div className="flex items-start gap-2.5">
								{ingestMutation.data.status === "success" ? (
									<CheckCircle2 className="mt-0.5 h-4 w-4 flex-shrink-0 text-emerald-600 dark:text-emerald-400" />
								) : (
									<AlertTriangle className="mt-0.5 h-4 w-4 flex-shrink-0 text-red-600 dark:text-red-400" />
								)}
								<div>
									<div className="font-bold">
										Status: {ingestMutation.data.status} &middot; Documents
										loaded: {ingestMutation.data.documentsLoaded}
									</div>
									<div className="mt-0.5 text-[var(--sea-ink-soft)]">
										{ingestMutation.data.message}
									</div>
								</div>
							</div>
						</div>
					)}

					<div className="flex flex-wrap items-center justify-between gap-3 border-t border-[var(--line)] pt-4">
						<p className="m-0 font-mono text-[11px] text-[var(--ink-muted)]">
							POST /api/documents
						</p>
						<button
							type="submit"
							disabled={
								ingestMutation.isPending ||
								!folderPath.trim() ||
								!effectiveDepartment
							}
							className="demo-button"
						>
							{ingestMutation.isPending ? (
								<>
									<Loader2 className="h-4 w-4 animate-spin" />
									Ingesting...
								</>
							) : (
								<>
									<UploadCloud className="h-4 w-4" />
									Ingest Documents
								</>
							)}
						</button>
					</div>
				</form>

				<aside className="space-y-5">
					<div className="demo-card space-y-3">
						<div className="flex items-center gap-2 text-[var(--sea-ink)]">
							<ShieldAlert className="h-4 w-4 text-rose-500" />
							<h2 className="demo-section-title">Index Maintenance</h2>
						</div>
						<p className="m-0 text-xs leading-relaxed text-[var(--sea-ink-soft)]">
							Calls <code>POST /api/clear</code> on <code>RagController</code>{" "}
							to clear indexed vector and BM25 data.
						</p>

						{!confirmClear ? (
							<button
								type="button"
								onClick={() => setConfirmClear(true)}
								className="demo-button demo-button-danger w-full"
							>
								<Trash2 className="h-4 w-4" />
								Clear Index
							</button>
						) : (
							<div className="space-y-2 rounded-xl border border-red-500/30 bg-red-500/10 p-3">
								<p className="m-0 text-xs font-semibold text-red-700 dark:text-red-200">
									Confirm sending <code>POST /api/clear</code>?
								</p>
								<div className="flex gap-2">
									<button
										type="button"
										onClick={() => clearMutation.mutate()}
										disabled={clearMutation.isPending}
										className="demo-button demo-button-danger flex-1 text-xs"
									>
										{clearMutation.isPending ? "Clearing..." : "Confirm"}
									</button>
									<button
										type="button"
										onClick={() => setConfirmClear(false)}
										className="demo-button demo-button-secondary text-xs"
									>
										Cancel
									</button>
								</div>
							</div>
						)}

						{clearError && (
							<p className="m-0 text-xs text-red-600 dark:text-red-400">
								{clearError}
							</p>
						)}

						{clearMutation.data && (
							<div className="demo-list-item text-xs">
								<div className="font-bold text-[var(--sea-ink)]">
									Response ({clearMutation.data.status})
								</div>
								<div className="mt-0.5 text-[var(--sea-ink-soft)]">
									{clearMutation.data.message}
								</div>
							</div>
						)}
					</div>

					<div className="demo-card space-y-3">
						<div className="flex items-center justify-between">
							<h2 className="demo-section-title">Recent Runs</h2>
							{history.length > 0 && (
								<button
									type="button"
									onClick={() => {
										setHistory([]);
										saveIngestHistory([]);
									}}
									className="text-xs font-semibold text-[var(--sea-ink-soft)] hover:text-[var(--sea-ink)]"
								>
									Clear log
								</button>
							)}
						</div>

						{history.length === 0 ? (
							<p className="m-0 text-xs text-[var(--ink-muted)]">
								No ingestion requests recorded in this browser yet.
							</p>
						) : (
							<div className="space-y-2.5">
								{history.slice(0, 6).map((item) => (
									<div
										key={item.id}
										className="demo-list-item space-y-1 text-xs"
									>
										<div className="flex items-center justify-between gap-2">
											<span
												className={`font-bold ${
													item.response.status === "success"
														? "text-emerald-600 dark:text-emerald-400"
														: "text-red-600 dark:text-red-400"
												}`}
											>
												{item.response.status.toUpperCase()} &middot;{" "}
												{item.response.documentsLoaded} docs
											</span>
											<span className="font-mono text-[11px] text-[var(--ink-muted)]">
												{new Date(item.timestamp).toLocaleTimeString([], {
													hour: "2-digit",
													minute: "2-digit",
												})}
											</span>
										</div>
										<div className="truncate font-mono text-[11px] text-[var(--sea-ink)]">
											{item.request.folderPath}
										</div>
										<div className="text-[var(--sea-ink-soft)]">
											{item.request.department} &middot;{" "}
											{item.request.sensitivity} &middot;{" "}
											{item.request.allowedRoles.join(", ") || "none"}
										</div>
										<div className="text-[var(--sea-ink-soft)]">
											{item.response.message}
										</div>
									</div>
								))}
							</div>
						)}
					</div>
				</aside>
			</div>
		</main>
	);
};

export const Route = createFileRoute("/documents")({
	component: DocumentsPage,
});
