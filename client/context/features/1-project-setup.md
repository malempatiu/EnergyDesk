# Project Setup 

## Overview

Initialize the EnergyDesk frontend application with a minimal, runnable foundation using the stack, tooling, and conventions defined in `@context/tech_stack.md`. 
The initial UI should render a single component displaying the application name (`EnergyDesk`).

## Requirements

- `Tech stack`: Follow the framework, build tool, language, styling, and project conventions specified in `@context/tech_stack.md`.
- `Directory structure`: Place all application source code inside the `src/` directory.
- `Root UI component`: Create a single component that renders the text `EnergyDesk` clearly on screen.
- `Runnability`: Include the necessary entry point and configuration files so the app builds and runs locally with the standard dev/build scripts for the chosen stack.

## Non-goals

- No backend API calls, data fetching, or mock server setup.
- No routing, state management, or additional UI components beyond the single app-name component.
- No extra features, styling systems, or dependencies beyond what `@context/tech_stack.md` requires for a baseline setup.

## Acceptance Criteria

- [ ] Running the project's dev command launches the app without errors or console warnings.

- [ ] Running the project's build command completes cleanly.

- [ ] The browser displays `EnergyDesk` from a single component located in `src/`.

- [ ] No source code lives outside `src/` (excluding root-level config and manifest files).
