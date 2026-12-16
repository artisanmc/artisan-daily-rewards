import { describe, expect, it } from "vitest";
import { dictionaries } from "./i18n";

const placeholders = (text: string) => [...text.matchAll(/\{\{(\w+)\}\}/g)].map((m) => m[1]).sort();

describe("the view's languages", () => {
  const english = dictionaries.en as Record<string, string>;

  for (const [lang, dict] of Object.entries(dictionaries)) {
    it(`${lang} translates every English text`, () => {
      expect(Object.keys(dict).sort()).toEqual(Object.keys(english).sort());
    });

    it(`${lang} keeps the values each text shows`, () => {
      for (const [key, text] of Object.entries(dict)) {
        expect(placeholders(text ?? ""), key).toEqual(placeholders(english[key] ?? ""));
      }
    });
  }
});
