# Copilot Instructions for intranet-frontend

## Project Overview
This is a Vue.js-based frontend for an intranet system. The project uses Vue CLI, Vuetify, and a modular component structure. It integrates with backend services via API calls (see `src/services/`).

## Key Architecture & Patterns
- **Component Structure:**
  - Main components are in `src/components/`, grouped by feature (e.g., `home/`, `Avisos/`, `Calendario/`).
  - Views are in `src/views/`, layouts in `src/layouts/`.
  - Shared logic is in `src/mixins/`.
- **State Management:**
  - Uses Vuex, with modules in `src/store/modules/`.
- **Routing:**
  - Configured in `src/router/index.js`.
- **Services:**
  - API communication is handled in `src/services/`, organized by domain.
- **Internationalization:**
  - Language files in `src/lang/` (e.g., `en.js`, `es.js`).
- **Styling:**
  - SCSS partials in `src/scss/`, global styles in `intranetv3.scss`.

## Developer Workflows
- **Install dependencies:** `npm install`
- **Start dev server:** `npm run serve`
- **Build for production:** `npm run build`
- **Lint code:** `npm run lint`
- **Run E2E tests:** `npm run test:e2e`

## Project-Specific Conventions
- **Component Naming:** PascalCase for components, kebab-case for file names.
- **Imports:** Use `@/` alias for `src/`.
- **API Services:** Each domain (e.g., `auth`, `menu`, `proyectos`) has its own service file/folder under `src/services/`.
- **Event Bus:** Cross-component communication via `src/eventBus.js`.
- **Vuetify:** UI components and theming are managed in `src/plugins/vuetify.js`.
- **No direct DOM manipulation:** Use Vue patterns for reactivity.

## Integration Points
- **Backend APIs:** All data flows through service modules in `src/services/`.
- **i18n:** Use `$t()` for translations, add new keys to `src/lang/en.js` and `es.js`.
- **Authentication:** Handled in `src/services/auth.service.js`.

## Examples
- To add a new feature, create a component in `src/components/feature/`, a service in `src/services/feature/`, and register routes/views as needed.
- For shared logic, add a mixin to `src/mixins/` and import it in your component.

---
If any conventions or workflows are unclear, please ask for clarification or check the README.md for basic commands.