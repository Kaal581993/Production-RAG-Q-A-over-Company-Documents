import { Link } from "@tanstack/react-router";
import {
	Activity,
	BookOpen,
	FolderUp,
	MessageSquareText,
	Sparkles,
} from "lucide-react";
import HealthPill from "./HealthPill";
import ThemeToggle from "./ThemeToggle";

const Header = () => {
	return (
		<header className="sticky top-0 z-50 border-b border-[var(--line)] bg-[var(--header-bg)] px-4 backdrop-blur-xl">
			<nav className="page-wrap flex flex-wrap items-center gap-3 py-3">
				<Link
					to="/"
					className="inline-flex flex-shrink-0 items-center gap-2.5 text-sm font-bold tracking-tight text-[var(--sea-ink)] no-underline"
				>
					<span className="inline-flex h-8 w-8 items-center justify-center rounded-xl bg-gradient-to-br from-teal-500 to-indigo-600 text-white shadow-sm">
						<Sparkles className="h-4 w-4" />
					</span>
					<span className="flex flex-col leading-none">
						<span className="text-sm font-extrabold tracking-tight text-[var(--sea-ink)]">
							CompanyDoc
						</span>
						<span className="text-[10px] font-semibold uppercase tracking-widest text-[var(--sea-ink-soft)]">
							Production RAG
						</span>
					</span>
				</Link>

				<div className="order-3 flex w-full flex-wrap items-center gap-1 border-t border-[var(--line)] pt-2 sm:order-none sm:ml-4 sm:w-auto sm:flex-nowrap sm:border-t-0 sm:pt-0">
					<Link
						to="/"
						className="nav-pill"
						activeProps={{ className: "nav-pill is-active" }}
						activeOptions={{ exact: true }}
					>
						<MessageSquareText className="h-3.5 w-3.5" />
						Ask Q&amp;A
					</Link>
					<Link
						to="/documents"
						className="nav-pill"
						activeProps={{ className: "nav-pill is-active" }}
					>
						<FolderUp className="h-3.5 w-3.5" />
						Documents
					</Link>
					<Link
						to="/traces"
						className="nav-pill"
						activeProps={{ className: "nav-pill is-active" }}
					>
						<Activity className="h-3.5 w-3.5" />
						Traces &amp; Health
					</Link>
					<Link
						to="/about"
						className="nav-pill"
						activeProps={{ className: "nav-pill is-active" }}
					>
						<BookOpen className="h-3.5 w-3.5" />
						API Guide
					</Link>
				</div>

				<div className="ml-auto flex items-center gap-2">
					<HealthPill />
					<ThemeToggle />
				</div>
			</nav>
		</header>
	);
};

export default Header;
