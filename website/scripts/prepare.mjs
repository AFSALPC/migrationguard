import { readFileSync, writeFileSync, mkdirSync, copyFileSync } from "node:fs";
import { posix } from "node:path";

const read = (file) =>
    readFileSync("../" + file, "utf8")
        .replaceAll("\r", "")
        .trim();
const root = "https://github.com/AFSALPC/migrationguard/blob/main/";
const readme = read("README.md");
const section = (from, to) => {
    const start = readme.indexOf(from);
    const end = readme.indexOf(to, start + from.length);
    if (start < 0 || end < 0) throw Error("Missing README section " + from);
    return readme.slice(start + from.length, end).trim();
};
const code = (lang, body) => "```" + lang + "\n" + body + "\n```";
const sql = (path) => code("sql", read("examples/" + path));
const cli =
    "java -jar target/migrationguard.jar validate --baseline examples/baseline/schema.sql --migrations examples/";
const valid = cli + "valid-migrations";
const bad = cli + "invalid-migrations/rollback";
const records = [];
let group = "Start here";
function page(id, title, description, source, body) {
    const text =
        body ??
        read(source)
            .replace(/^# .+\n/, "")
            .trim();
    records.push({ id, title, description, group, source, text });
}
page(
    "introduction",
    "Introduction",
    "Learn what MigrationGuard tests and how it fits into a PostgreSQL deployment workflow.",
    "README.md",
    `MigrationGuard runs SQL files against a clean PostgreSQL database in Docker. Give it a baseline that represents the state before deployment, then point it at the directory of changes.

## What it checks

${section("## What it checks", "## How it works")}

## Where it fits

${section("### Alongside migration tools", "## What it checks")}

## Before you begin

Use trusted SQL and synthetic fixtures. A passing run only covers the supplied data, schema and PostgreSQL major. [Build from source](docs/installation.md) with JDK 21. No prebuilt application is included in v0.1.0.`,
);
page(
    "getting-started",
    "Getting started",
    "Check prerequisites and test your first SQL migration in a new PostgreSQL container.",
    "docs/getting-started.md",
    `## Prerequisites

Install a JDK 21, Git and Docker with Linux containers. Start Docker and check for a server in the output. The Maven Wrapper fetches Maven on first use.

${code("sh", "java -version\ngit --version\ndocker version")}

## Run the included example

[Install from source](installation.md) or follow the [quick start](quick-start.md) to build and test the three employee migrations.

## Create your own file

${read("docs/getting-started.md").split("\n").slice(2).join("\n")}`,
);
page(
    "installation",
    "Installation",
    "Build the v0.1.0 source release with the Maven Wrapper on Windows, Linux or macOS.",
    "docs/installation.md",
);
page(
    "quick-start",
    "Quick start",
    "Clone the release, build the JAR and validate the employee migrations.",
    "README.md",
    section("## Quick start", "## Why run").replaceAll("### ", "## "),
);
group = "CLI and inputs";
page(
    "cli-reference",
    "CLI reference",
    "Explore validate flags, defaults, output fields and exit codes.",
    "docs/cli-reference.md",
    "## Commands and options\n\n" + read("docs/cli-reference.md").split("\n").slice(2).join("\n"),
);
page(
    "configuration",
    "Configuration",
    "Set PostgreSQL versions, input paths, timeouts and report destinations.",
    "docs/configuration.md",
);
page(
    "baseline-schema",
    "Baseline schema",
    "Set up an initial schema and representative rows before testing migrations.",
    "examples/baseline/schema.sql",
    `The optional baseline runs once before the first migration. Without it, your scripts start with an empty user schema. Keep the baseline outside the migration directory.

## Employee schema

The example creates departments, roles, employees and assignments. The fixture supplies the data needed for the update in the first migration.

${sql("baseline/schema.sql")}

## Run the baseline

${code("sh", valid)}

A failed baseline skips every migration and returns exit 1. The baseline is reported separately from the migration counters.`,
);
page(
    "migration-naming",
    "Migration naming conventions",
    "Name versioned SQL files and avoid duplicate versions or invalid paths.",
    "docs/configuration.md",
    `## Numeric ordering

The example files run in this order, even though the last filename uses fewer leading digits.

${code("text", "V001__employee_email.sql\nV002__add_support.sql\nV10__employee_label.sql")}

## Discovery rules

${read("docs/configuration.md").split("## Input contract")[1].split("## Runtime")[0].trim()}`,
);
group = "Examples";
page(
    "successful-migration",
    "Successful migration example",
    "Add an employee email, insert support staff and create a PostgreSQL function.",
    "README.md",
    `## Run the example

${code("sh", valid)}

## First migration

${sql("valid-migrations/V001__employee_email.sql")}

The second file adds a department, a role and an employee. The last creates a PL/pgSQL function. Each successful file commits before the next one runs.

## Expected result

${section("Timings vary.", "## Quick start")}

Exit 0 means all three migrations passed. Timings vary by machine.`,
);
page(
    "failed-migration",
    "Failed migration example",
    "Reproduce a NOT NULL violation and understand PostgreSQL SQLState 23502.",
    "README.md",
    "## Reproduce the failure\n\n" +
        section("## Reproduce a failure", "### PostgreSQL errors") +
        "\n\n## Correct the input\n\nSupply a non-null employee name in the INSERT. If the first script now commits, remove the second CREATE TABLE or adapt it before rerunning. The second file exists to demonstrate recovery.",
);
page(
    "transaction-rollback",
    "Transaction rollback",
    "See why one failed SQL file can be followed by a successful one.",
    "examples/invalid-migrations/rollback/V2__retry_onboarding.sql",
    `## First transaction

${sql("invalid-migrations/rollback/V1__rollback.sql")}

The insert violates the NOT NULL constraint. PostgreSQL rolls back the entire file, including the table creation.

## Retry the table creation

${sql("invalid-migrations/rollback/V2__retry_onboarding.sql")}

The retry succeeds because the table no longer exists. Earlier successful files stay committed in the disposable database. The overall run still exits with 1.

## Stop after a failure

${code("sh", bad + " --fail-fast")}

The retry is now skipped. A lost session or failed rollback stops execution with exit 3.`,
);
group = "Reports and CI";
page(
    "postgresql-errors",
    "PostgreSQL error reference",
    "Look up SQLState codes for constraint, syntax and transaction errors.",
    "README.md",
    "## SQLState codes\n\n" +
        section("### PostgreSQL errors", "## JSON reporting") +
        "\n\n## Diagnose a failure\n\nFor 23502, check the named column for a missing value. For 23503, insert the referenced row first. For 23505, check duplicate values and sequence state. Review the first failed file before investigating dependent failures.",
);
page(
    "json-reporting",
    "JSON reporting",
    "Save validation results as JSON and interpret failures in automation.",
    "README.md",
    "## Save a report\n\n" +
        section("## JSON reporting", "## CI/CD") +
        "\n\n## Reading results\n\n" +
        read("docs/cli-reference.md").split("## Results")[1].split("| Exit |")[0].trim(),
);
page(
    "exit-codes",
    "Exit codes",
    "Distinguish SQL failures from input errors and infrastructure problems.",
    "docs/cli-reference.md",
    "## Process results\n\n| Exit |" +
        read("docs/cli-reference.md").split("| Exit |")[1] +
        "\n\n## Inspect the last command\n\nUse `$LASTEXITCODE` in PowerShell or `echo $?` in a Unix shell immediately after validation.",
);
page(
    "github-actions",
    "GitHub Actions integration",
    "Gate a workflow on SQL validation and retain a JSON report.",
    "examples/github-actions/validate.yml",
    `## Validate on Ubuntu

Copy this example into .github/workflows/validate.yml in a trusted checkout containing the CLI source and examples. Run it manually from Actions. Adjust the paths for your SQL.

${code("yaml", read("examples/github-actions/validate.yml"))}

## Inspect the report

A nonzero exit fails the validation step. The final step attempts to save the report even after SQL failure. An input or infrastructure error can leave no JSON file. Review the report for sensitive identifiers before sharing.`,
);
group = "Project";
page(
    "architecture",
    "Architecture",
    "Follow SQL discovery, container creation, JDBC transactions and cleanup.",
    "docs/architecture.md",
);
page(
    "troubleshooting",
    "Troubleshooting",
    "Resolve setup, Docker connectivity, SQL discovery and report file issues.",
    "docs/troubleshooting.md",
    "## Common issues\n\n" + read("docs/troubleshooting.md").split("\n").slice(2).join("\n"),
);
page(
    "security",
    "Security considerations",
    "Understand Docker access, trusted SQL and private vulnerability reporting.",
    "SECURITY.md",
);
page(
    "contributing",
    "Contributing",
    "Build, test and submit changes to MigrationGuard.",
    "CONTRIBUTING.md",
);
page(
    "roadmap",
    "Roadmap",
    "Explore proposed work after the PostgreSQL CLI release.",
    "ROADMAP.md",
    "Version 0.1.0 ships as a source-only PostgreSQL CLI. These proposals are planning targets, subject to feedback and verification.\n\n## 0.2.0" +
        read("ROADMAP.md").split("## 0.2.0")[1],
);
page(
    "changelog",
    "Changelog",
    "Review features and fixes in the initial v0.1.0 source release.",
    "CHANGELOG.md",
    read("CHANGELOG.md").split("## [Unreleased]")[1].trim(),
);

mkdirSync("generated/docs", { recursive: true });
records.forEach(({ id, text, ...data }, order) => {
    const linked = text.replace(/\]\(([^)]+)\)/g, (all, href) => {
        if (/^(https?:|#)/.test(href)) return all;
        const [file, hash] = href.split("#");
        const path = posix.join(posix.dirname(data.source), file);
        const target = records.find((p) => p.source === path && path !== "README.md");
        const url =
            path === "docs/quick-start.md"
                ? "/migrationguard/docs/quick-start/"
                : target
                  ? "/migrationguard/docs/" + target.id + "/"
                  : root + path;
        return "](" + url + (hash ? "#" + hash : "") + ")";
    });
    writeFileSync(
        "generated/docs/" + id + ".md",
        "---\n" + JSON.stringify({ ...data, order }) + "\n---\n\n" + linked + "\n",
    );
});
for (const font of ["inter", "jetbrains-mono"]) {
    copyFileSync(
        "node_modules/@fontsource-variable/" + font + "/LICENSE",
        "public/" + font + "-license.txt",
    );
}
copyFileSync("node_modules/@lucide/astro/LICENSE", "public/lucide-license.txt");
copyFileSync("../docs/assets/social-preview.png", "public/social-preview.png");
