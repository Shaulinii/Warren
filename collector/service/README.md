# collector:service: serviciul de accesibilitate

`WarrenAccessibilityService` prinde evenimentele de ecran din aplicațiile din `res/xml/warren_accessibility.xml`, face o copie text a ecranului (`ScreenNode`) și o dă parserului platformei. Vezi [collector/README.md](../README.md) pentru tot fluxul.

- Nu știe de TikTok sau YouTube: primește parserele prin `CollectorHost`, pe care îl implementează `WarrenApplication`.
- Sare peste nodurile invizibile, adică peste video-urile preîncărcate.
- Citește ecranul după ce derularea se oprește (400 ms), dar măcar o dată la 1,5 s.
- În debug scrie arborele în logcat, cu tag-ul `WarrenTree`.
- `CollectorStatus.running` spune dacă serviciul rulează cu adevărat, nu doar dacă e bifat în setări. Aplicația copilului arată un avertisment roșu când nu rulează.

Stare: **funcțional**, netestat încă pe telefon.
