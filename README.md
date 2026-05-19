_Csapat neve_: **BitBros**

_Csapattagok_: **Mali Gergő, Száraz Tomás, Papp Ákos, Kukoricás Ádám**

# A játék rövid leírása:

A játék egy 2 dimenziós felülnézetes térképen játszódik, amelyen városok, ipari létesítmények, az ezeket összekötő úthálózat és terepi objektumok találhatóak. A játékos utakat építhet, megállókat helyezhet el az úthálózaton, közúti járműveket vásárolhat, útvonalakat definiálhat, és ezek segítségével árukat és/vagy utasokat szállíthat. A játék valós időben fut, de az idő múlása gyorsítható.

# Bemutató videó:

https://youtu.be/vRup2rW1kQw

# Választott részfeladatok:


- Erdők [0.5 komplexitás]
- Folyók és tavak [0.5 komplexitás]
- Garázs [0.5 komplexitás]
- Járművek előzése [0.5 komplexitás]
- Minimap [0.5 komplexitás]
- Perzisztencia [0.5 komplexitás]

# Funkcionális követelmények:

## Általános (Menüelemek)


- **Új játék indítása (Új Játék):** Új szimuláció indítása alaphelyzetből.
- **Játék betöltése (Betöltés):** Korábban elmentett állás kiválasztása és folytatása (hibás mentések lekezelésével).
- **Beállítások (Beállítás):** Hangerő, teljes képernyős mód és FPS limit módosítása.
- **Kilépés (Kilépés):** Kilépés az alkalmazásból megerősítéssel.


## Játék kezdete előtt


- **Játékos adatainak megadása:** A vállalat nevének és a kezdő tőkének beállítása.

## Játék közben

- Infrastruktúra építése:
    - Utak lehelyezése üres vagy erdős mezőkre (erdőirtás extra költségével). Automatikus kereszteződés- és kanyargenerálás.
    - Hidak építése vizek felett (három eltérő típussal, sebesség- és hosszkorlátokkal).
    - Megállók elhelyezése városok és üzemek mellé.
    - Garázsok építése és úthálózathoz kötése.

- **Járműmenedzsment:**
    - Járművek (Ikarus, IFA) vásárlása és eladása a garázsban.
    - Dinamikus városi és ipari ajánlatok felvétele, célállomások automatikus kijelölése.
    - Járművek állapotromlásának kezelése és javítása.

- **Szimuláció és interakció:**
    - **Időkezelés:** Szüneteltetés, normál, 2x és 4x sebesség fokozatok.
    - **Gazdaság:** Profit termelése áruszállításból, költségek levonása. Negatív egyenleg esetén Game Over állapot és csőd képernyő.
    - **Navigáció:** A pálya mozgatása (drag) és tájékozódás az interaktív Minimap segítségével.
    - **Forgalom és Útvonalkeresés:** A járművek beépített BFS algoritmussal találják meg a céljukat, előzésüket a szemközti sáv használatával hajtják végre és intelligensen várakoznak a kereszteződésekben. NPC autók is színesítik a forgalmat.

- **Játékállás mentése:** Az aktuális állapot (járműpozíciók, sérülések, tőke, letett épületek) rögzítése JSON fájlokba.

# Képernyőképek:

![Főmenü](uploads/68c33b32d45ef8385ad384185e8b07f6/k%C3%A9p.png)

![Szünet menü](uploads/7071b32e22313f85423f181e58d0e44f/k%C3%A9p.png)

![Játékmenet kinézet](uploads/a1763de2b3c6bd2becd4c0b391dde3b4/k%C3%A9p.png)

**A kezelőfelületen fellelhető gombok: Undo-Redo, Törlés, Creator, Menedzsment, Áttekintő, Szünet, Play, Gyorsítás (2X), Gyorsítás (4X)**

![Betöltés ablak](uploads/4b9a5eafe2717bde264a91693a2edd87/k%C3%A9p.png)

![Új játék ablak](uploads/81c2a7ada7dd440579952ec9ccd69bb2/k%C3%A9p.png)

![Beállítások ablak](uploads/a958cd4747f6abd4591a45eccacc8cca/k%C3%A9p.png)