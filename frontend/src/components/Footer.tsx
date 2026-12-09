const Footer = () => {
	const year = new Date().getFullYear();

	return (
		<footer className="site-footer mt-16 px-4 py-6 text-[var(--sea-ink-soft)]">
			<div className="page-wrap flex flex-col items-center justify-between gap-2 text-center sm:flex-row sm:text-left">
				<p className="m-0 text-xs font-medium">
					&copy; {year} CompanyDoc Production RAG &middot; Micronaut &amp;
					LangChain4j
				</p>
				<p className="m-0 font-mono text-[11px] text-[var(--ink-muted)]">
					TanStack Start &middot; Router &middot; Query
				</p>
			</div>
		</footer>
	);
};

export default Footer;
