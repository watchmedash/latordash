# Tagalog review

**Outcome: reviewed and confirmed as written, August 2026, by a Tagalog speaker
(the repo owner).** No corrections were needed — including the eight lines below
that I had flagged as doubtful, which are marked ⚠ and were confirmed as-is.

**On register: *po* is optional.** Both forms are natural Tagalog, so the mixed
usage across the set is fine and no change was made. Do not "fix" it later for
consistency's sake — that was asked and answered.

**On the machine fallback: judged fine.** The reviewer looked at the OPUS-MT
output at the bottom of this file and found it usable as a fallback — odd in
places, but not misleading. Tagalog free text may therefore be machine
translated, *labelled as machine output*, with the curated phrases still
answering first. This makes Tagalog the only one of the four with a sanctioned
fallback; the same model family is explicitly **not** sanctioned for Urdu, where
it inverts a wage complaint into a confession.

Both questions raised by this sheet are now answered. Nothing here is open.

The 40 phrases Dashlator ships, in the Tagalog written for it.

**If this is re-reviewed later:** anything wrong or unnatural, write the fix on
the `fix:` line, and copy this file's shape for the other languages — Hindi,
Arabic and Urdu are still unreviewed. The ⚠ marks are the lines the author was
least confident about, which is where a review is worth starting.

Two things worth deciding as you go, because they run across the whole set:

- ~~**Register.** I was inconsistent about *po*.~~ **Answered: *po* is optional.**
  The mixed usage stands.
- **Loanwords.** I kept English where it is what people actually say
  ("recruitment agent", "ID", "allergic"). Say if that reads wrong.

---

## Basics

### 1. Thank you.

    mine: Salamat.
    fix:  

### 2. I need help.

    mine: Kailangan ko ng tulong.
    fix:  

### 3. I do not understand.

    mine: Hindi ko maintindihan.
    fix:  

### 4. Please speak slowly. ⚠

    mine: Pakidahan-dahan po ang pagsasalita.
    fix:  

*My doubt: reads awkwardly to me*

### 5. Please write it down for me.

    mine: Pakisulat po ninyo ito para sa akin.
    fix:  

### 6. Do you speak English?

    mine: Marunong po ba kayong mag-Ingles?
    fix:  

### 7. Please wait a moment. ⚠

    mine: Sandali lang po.
    fix:  

*My doubt: too curt?*

### 8. Where is the toilet?

    mine: Nasaan ang banyo?
    fix:  

### 9. Where is the nearest bus stop?

    mine: Nasaan ang pinakamalapit na hintuan ng bus?
    fix:  

## Health

### 10. Where is the hospital?

    mine: Nasaan ang ospital?
    fix:  

### 11. I need a doctor.

    mine: Kailangan ko ng doktor.
    fix:  

### 12. Please call an ambulance.

    mine: Pakitawag po ang ambulansya.
    fix:  

### 13. It hurts here.

    mine: Masakit dito.
    fix:  

### 14. I was injured at work. ⚠

    mine: Nasugatan ako sa trabaho.
    fix:  

*My doubt: 'nasugatan' sounds like a wound — is it right for a work injury?*

### 15. I have a fever.

    mine: May lagnat ako.
    fix:  

### 16. I need medicine.

    mine: Kailangan ko ng gamot.
    fix:  

### 17. I am allergic to this medicine.

    mine: Allergic ako sa gamot na ito.
    fix:  

## Work

### 18. I have not been paid this month.

    mine: Hindi pa ako nabayaran ngayong buwan.
    fix:  

### 19. I have not been paid for three months.

    mine: Tatlong buwan na akong hindi nababayaran.
    fix:  

### 20. How much is my salary?

    mine: Magkano ang sahod ko?
    fix:  

### 21. I am working more hours than my contract.

    mine: Mas marami akong oras na trabaho kaysa sa kontrata ko.
    fix:  

### 22. I want to see my contract.

    mine: Gusto kong makita ang kontrata ko.
    fix:  

### 23. I need a day of rest. ⚠

    mine: Kailangan ko ng araw ng pahinga.
    fix:  

*My doubt: clunky*

### 24. This work is not safe.

    mine: Hindi ligtas ang trabahong ito.
    fix:  

### 25. I want to speak to my employer.

    mine: Gusto kong makausap ang amo ko.
    fix:  

## Papers

### 26. My passport is with my employer. ⚠

    mine: Ang pasaporte ko ay nasa amo ko.
    fix:  

*My doubt: the 'ay' construction feels stiff for speech*

### 27. Please return my passport.

    mine: Pakibalik po ang pasaporte ko.
    fix:  

### 28. I need my identity card. ⚠

    mine: Kailangan ko ang ID ko.
    fix:  

*My doubt: 'ID' vs something fuller?*

### 29. I do not understand this paper. Please explain it.

    mine: Hindi ko maintindihan ang papel na ito. Pakipaliwanag po.
    fix:  

### 30. I want to contact my embassy.

    mine: Gusto kong makontak ang embahada ko.
    fix:  

### 31. I paid a fee to a recruitment agent. ⚠

    mine: Nagbayad ako ng bayad sa recruitment agent.
    fix:  

*My doubt: bayad twice; and should 'recruitment agent' be Tagalog or left as-is?*

## Market

### 32. How much does this cost?

    mine: Magkano ito?
    fix:  

### 33. That is too expensive.

    mine: Masyadong mahal iyan.
    fix:  

### 34. I will take this one.

    mine: Kukunin ko ito.
    fix:  

### 35. Do you have change?

    mine: May sukli po ba kayo?
    fix:  

### 36. Where can I buy food?

    mine: Saan ako makakabili ng pagkain?
    fix:  

## Home

### 37. Where can I get drinking water?

    mine: Saan ako makakakuha ng tubig na maiinom?
    fix:  

### 38. There is no water where I live.

    mine: Walang tubig sa tinitirhan ko.
    fix:  

### 39. Too many people share this room. ⚠

    mine: Masyadong maraming tao sa kwartong ito.
    fix:  

*My doubt: kwarto or silid?*

### 40. The door is locked from the outside.

    mine: Nakakandado ang pinto mula sa labas.
    fix:  

---

## Second question: is the machine good enough?

Separately from the corpus — Mozilla has no Tagalog model, so if Dashlator ever
translates free text into Tagalog it would be with Helsinki OPUS-MT, which scored
best of the four languages on paper. Whether that is *usable* is a judgement no
score can make.

Here is what it produced for a dozen of the phrases above. The question was not
"is it as good as yours" — it was **"would this mislead someone, or just sound
odd?"**

**Answered: odd, not misleading. Approved as a fallback.**

**Do you have change?**

    mine   : May sukli po ba kayo?
    machine: Ikaw ba'y may pagbabago?
    verdict: 

**How much does this cost?**

    mine   : Magkano ito?
    machine: Gaano kalaki ang halaga nito?
    verdict: 

**I want to speak to my employer.**

    mine   : Gusto kong makausap ang amo ko.
    machine: Nais kong makipag - usap sa aking amo.
    verdict: 

**I paid a fee to a recruitment agent.**

    mine   : Nagbayad ako ng bayad sa recruitment agent.
    machine: Ako'y nagbayad ng bayad sa isang ahente sa pangangalap.
    verdict: 

**I have not been paid for three months.**

    mine   : Tatlong buwan na akong hindi nababayaran.
    machine: Hindi ako nabayaran sa loob ng tatlong buwan.
    verdict: 

**My passport is with my employer.**

    mine   : Ang pasaporte ko ay nasa amo ko.
    machine: Ang pasaporte ko ay nasa aking amo.
    verdict: 

**Please return my passport.**

    mine   : Pakibalik po ang pasaporte ko.
    machine: Pakisuyong ibalik ang aking pasaporte.
    verdict: 

**I want to contact my embassy.**

    mine   : Gusto kong makontak ang embahada ko.
    machine: Nais kong makipag - ugnayan sa aking embahada.
    verdict: 

**I was injured at work.**

    mine   : Nasugatan ako sa trabaho.
    machine: Ako'y nasaktan sa trabaho.
    verdict: 

**The door is locked from the outside.**

    mine   : Nakakandado ang pinto mula sa labas.
    machine: Nakakandado ang pinto mula sa labas.
    verdict: 

**Please call an ambulance.**

    mine   : Pakitawag po ang ambulansya.
    machine: Pakisuyong tumawag ng ambulansiya.
    verdict: 

**I do not understand this paper. Please explain it.**

    mine   : Hindi ko maintindihan ang papel na ito. Pakipaliwanag po.
    machine: Hindi ko maintindihan ang papel na ito.
    verdict: 

