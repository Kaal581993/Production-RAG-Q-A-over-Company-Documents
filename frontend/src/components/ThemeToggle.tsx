import { Monitor, Moon, Sun } from "lucide-react";
import { useEffect, useState } from "react";

type ThemeMode = "light" | "dark" | "auto";

const getInitialMode = (): ThemeMode => {
	if (typeof window === "undefined") {
		return "auto";
	}

	const stored = window.localStorage.getItem("theme");
	if (stored === "light" || stored === "dark" || stored === "auto") {
		return stored;
	}

	return "auto";
};

const applyThemeMode = (mode: ThemeMode) => {
	const prefersDark = window.matchMedia("(prefers-color-scheme: dark)").matches;
	const resolved = mode === "auto" ? (prefersDark ? "dark" : "light") : mode;

	document.documentElement.classList.remove("light", "dark");
	document.documentElement.classList.add(resolved);

	if (mode === "auto") {
		document.documentElement.removeAttribute("data-theme");
	} else {
		document.documentElement.setAttribute("data-theme", mode);
	}

	document.documentElement.style.colorScheme = resolved;
};

const THEME_OPTIONS: Array<{
	value: ThemeMode;
	label: string;
	Icon: typeof Sun;
}> = [
	{ value: "light", label: "Light", Icon: Sun },
	{ value: "dark", label: "Dark", Icon: Moon },
	{ value: "auto", label: "System", Icon: Monitor },
];

const ThemeToggle = () => {
	const [mode, setMode] = useState<ThemeMode>("auto");

	useEffect(() => {
		const initialMode = getInitialMode();
		setMode(initialMode);
		applyThemeMode(initialMode);
	}, []);

	useEffect(() => {
		if (mode !== "auto") {
			return;
		}

		const media = window.matchMedia("(prefers-color-scheme: dark)");
		const onChange = () => applyThemeMode("auto");

		media.addEventListener("change", onChange);
		return () => {
			media.removeEventListener("change", onChange);
		};
	}, [mode]);

	const selectMode = (nextMode: ThemeMode) => {
		setMode(nextMode);
		applyThemeMode(nextMode);
		window.localStorage.setItem("theme", nextMode);
	};

	return (
		<fieldset
			aria-label="Color theme"
			className="m-0 inline-flex items-center rounded-full border border-[var(--chip-line)] bg-[var(--chip-bg)] p-0.5 shadow-xs"
		>
			{THEME_OPTIONS.map(({ value, label, Icon }) => {
				const active = mode === value;
				return (
					<button
						key={value}
						type="button"
						aria-pressed={active}
						aria-label={`${label} theme`}
						title={`${label} theme`}
						onClick={() => selectMode(value)}
						className={`inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-semibold transition ${
							active
								? "bg-[var(--sea-ink)] text-[var(--bg-canvas)] shadow-xs"
								: "text-[var(--sea-ink-soft)] hover:text-[var(--sea-ink)]"
						}`}
					>
						<Icon className="h-3.5 w-3.5" />
						<span className="hidden md:inline">{label}</span>
					</button>
				);
			})}
		</fieldset>
	);
};

export default ThemeToggle;
