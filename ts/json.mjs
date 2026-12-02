// The `sysml/json` entry point: the runtime and the generated metadata tables, for models read from
// interchange JSON (`Model.fromFullJson`), without the SysML Toolkit backend, the standard-library loader and the
// engine and Pilot backends. Those modules reach Node's modules (on demand, where they run in Node), which a
// bundler for the browser reports even when they are never called; an application that only reads JSON imports
// this entry instead of `sysml`.
export * from "./runtime.mjs";
export { ABSTRACT, FINDS, HIERARCHY, OPS, PROPS } from "./meta.mjs";
