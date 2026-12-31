import { getProcessor, LangVariant } from "sh-syntax";
import wasmUrl from "sh-syntax/main.wasm?url";

const processShell = getProcessor(() => fetch(wasmUrl));

export function formatShell(script) {
  return processShell(script.replace(/\r\n/g, "\n"), {
    variant: LangVariant.LangBash,
    indent: 2,
    keepComments: true,
    print: true,
  });
}
