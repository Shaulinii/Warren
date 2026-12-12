# feature:demo: istoric simulat pentru prezentare

`DemoHistoryGenerator` generează 14 zile de postări TikTok inventate: 5 zile normale, apoi un feed care alunecă treptat spre diete extreme (`BODY_IMAGE`). Stare: **funcțional**.

- Postările **nu au etichete**. Trec prin clasificatorul real, la fel ca cele citite de pe ecran, deci demo-ul arată cum funcționează aplicația cu adevărat.
- Același seed dă mereu același istoric, ca demo-ul să fie la fel la fiecare rulare.
- Fiecare zi are 35–45 de postări, între orele 15 și 22, fără duplicate.
- Postările sunt împărțite pe TikTok (~60%), YouTube Shorts și Instagram Reels. Cu cât deriva crește, cu atât mai multe postări sunt mutate seara târziu (22–24). Asta nu schimbă ziua alertei.
- Curba implicită (`DEFAULT_DRIFT_CURVE`), cu procentul de conținut de risc pe zi:

```
zilele 1–5:   3%  2%  4%  3%  3%    tiparul
zilele 6–14:  5%  9%  15% 22% 28% 33% 38% 42% 45%
```

Cu pragurile din `feature:analysis`, alerta de derivă apare în **ziua 10**.

Textele sunt în [`DemoContent.kt`](src/main/kotlin/ro/warren/demo/DemoContent.kt). Există texte și pentru `GAMBLING`, dacă vrem alt scenariu.

## Cum verificăm că demo-ul nu se strică

`app/src/test/.../DemoScenarioTest.kt` rulează tot drumul: generator → clasificator → detectarea derivei. Testul pică dacă cineva schimbă listele de cuvinte și:
- postările normale ajung clasificate ca risc;
- postările de derivă nu mai sunt recunoscute;
- alerta nu mai apare în ziua 10.

Testează: `./gradlew :app:testDebugUnitTest`
