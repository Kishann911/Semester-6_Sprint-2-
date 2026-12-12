<div align="center">

<img src="docs/banner-sprint2.jpg" alt="ITM Skills University · Semester 6 Sprint 2 Portfolio Banner" width="100%" />

<br />

# ITM Skills University — Semester 6 Sprint 2 Examination Projects

### **Three Production-Grade Case Studies in RAG Engineering, String Algorithms & Full-Stack QA**

[![University](https://img.shields.io/badge/University-ITM%20Skills%20University-0F172A?style=for-the-badge&logo=academia&logoColor=38BDF8)](README.md)
[![Exam](https://img.shields.io/badge/Exam-Semester%206%20%C2%B7%20Sprint%202-1D4ED8?style=for-the-badge)](README.md)
[![Student](https://img.shields.io/badge/Student-Kishan%20Ravindranath%20Ojha-059669?style=for-the-badge)](README.md)
[![Roll%20No](https://img.shields.io/badge/Roll%20No-1500096724160-7C3AED?style=for-the-badge)](README.md)
[![Cohort](https://img.shields.io/badge/Cohort-Mark%20Zuckerberg-EA580C?style=for-the-badge)](README.md)

</div>

---

> **About This Repository:** This repository contains the three official **Semester 6 Sprint 2 Examination Projects** submitted at **ITM Skills University** by **Kishan Ravindranath Ojha** (`1500096724160`, Cohort **Mark Zuckerberg**). Every project pairs complete analytical documentation and a bespoke themed **4-page PDF Dossier** with working code, automated tests, benchmarks, and interactive visualizers.

<div align="center">
  <img src="docs/portfolio-architecture.svg" alt="Sprint 2 Three-Project Architecture Hub" width="100%" />
</div>

---

## Project Showcase (Bento Overview)

<table>
  <tr>
    <td width="33.3%" valign="top">
      <div align="center">
        <a href="01-LLM-RAG-PS60-choosing-k/README.md">
          <img src="01-LLM-RAG-PS60-choosing-k/docs/hero-chilika-rag.jpg" alt="PS 60 RAG" width="100%" />
        </a>
        <h3>01 · LLMs, RAG &amp; Agentic AI</h3>
        <p><strong>PS 60 · Choosing <em>k</em> in RAG</strong><br/><em>Chilika Fisheries Assistant</em></p>
      </div>
      <ul>
        <li><strong>Immediate Decision:</strong> <code>k = 8</code> under 3.5 s p95 (<strong>0.80</strong> correctness, <strong>Rs. 1.20</strong> marginal cost)</li>
        <li><strong>Core Fix:</strong> Status pre-filter + Retrieve 12 &rarr; Rerank 4 (<strong>0%</strong> withdrawn exposure, <strong>0.952</strong> rank-weighted precision)</li>
        <li><strong>Includes:</strong> Python retrieval lab, interactive decision dashboard, <strong>18/18</strong> passing tests</li>
      </ul>
      <p align="center">
        <a href="01-LLM-RAG-PS60-choosing-k/README.md"><strong>Open README</strong></a> &middot;
        <a href="01-LLM-RAG-PS60-choosing-k/LLM-RAG-PS60-Chilika-Fisheries-Case-Study.pdf"><strong>PDF Dossier (Glassmorphism)</strong></a>
      </p>
    </td>
    <td width="33.3%" valign="top">
      <div align="center">
        <a href="02-DSA3-PS35-aho-corasick-content-filter/README.md">
          <img src="02-DSA3-PS35-aho-corasick-content-filter/docs/hero-stream-filter.jpg" alt="PS 35 DSA" width="100%" />
        </a>
        <h3>02 · Data Structures &amp; Alg. III</h3>
        <p><strong>Case Study 35 · Content Filter</strong><br/><em>Multi-Language Aho&#8211;Corasick</em></p>
      </div>
      <ul>
        <li><strong>Algorithm:</strong> Single-pass <code>O(n + z)</code> scanning + <code>O(n + L)</code> overlap counting</li>
        <li><strong>Unicode Hardening:</strong> NFKD + casefold + zero-width strip + <code>origin[]</code> span map across <strong>10 scripts</strong></li>
        <li><strong>Benchmark:</strong> <strong>15.4&times; faster</strong> than C <code>str.find</code> at 19,780 patterns; <strong>44/44</strong> passing tests + live visualizer</li>
      </ul>
      <p align="center">
        <a href="02-DSA3-PS35-aho-corasick-content-filter/README.md"><strong>Open README</strong></a> &middot;
        <a href="02-DSA3-PS35-aho-corasick-content-filter/DSA3-PS35-Aho-Corasick-Content-Filter.pdf"><strong>PDF Dossier (Neo-Brutalism)</strong></a>
      </p>
    </td>
    <td width="33.3%" valign="top">
      <div align="center">
        <a href="03-STQA-CS04-automation-exercise/README.md">
          <img src="03-STQA-CS04-automation-exercise/docs/hero-qa-bench.jpg" alt="CS 04 STQA" width="100%" />
        </a>
        <h3>03 · Software Testing &amp; QA</h3>
        <p><strong>Case Study 4 · E-Commerce QA</strong><br/><em>AutomationExercise + 14 APIs</em></p>
      </div>
      <ul>
        <li><strong>Stack:</strong> Java 17/21 + Selenium 4 + TestNG + POM + REST Assured + Cypress + JMeter + Jenkins</li>
        <li><strong>Coverage:</strong> <strong>42/42</strong> TestNG runs, <strong>100%</strong> RTM (28 Reqs, 82% automated)</li>
        <li><strong>Impact:</strong> DNS-level Google AdBlocker + <strong>4 live defects</strong> found (<code>BUG-01</code> Critical payment flaw)</li>
      </ul>
      <p align="center">
        <a href="03-STQA-CS04-automation-exercise/README.md"><strong>Open README</strong></a> &middot;
        <a href="03-STQA-CS04-automation-exercise/STQA-CS04-Automation-Exercise-QA-Report.pdf"><strong>PDF Dossier (Skeuomorphism)</strong></a>
      </p>
    </td>
  </tr>
</table>

---

## Run Everything in Two Minutes

| Track | Requirements | Quick Verification Commands | Interactive UI / Reports |
| :--- | :--- | :--- | :--- |
| **01 · RAG (`rag_k`)** | Python 3.10+ *(stdlib only)* | `cd 01-LLM-RAG-PS60-choosing-k && python3 -m rag_k report && python3 -m rag_k lab && python3 -m unittest discover -s tests` | [`dashboard/index.html`](01-LLM-RAG-PS60-choosing-k/dashboard/index.html) |
| **02 · DSA-III (`aho_corasick`)** | Python 3.10+ *(stdlib only)* | `cd 02-DSA3-PS35-aho-corasick-content-filter && python3 -m aho_corasick demo && python3 -m unittest discover -s tests -v` | [`visualizer/index.html`](02-DSA3-PS35-aho-corasick-content-filter/visualizer/index.html) |
| **03 · STQA (`automation-exercise`)** | JDK 17/21 + Chrome | `cd 03-STQA-CS04-automation-exercise && ./mvnw test -DsuiteXmlFile=suites/smoke.xml -Dheadless=true` | [`TEST_PLAN.md`](03-STQA-CS04-automation-exercise/docs/TEST_PLAN.md) · [`RTM.md`](03-STQA-CS04-automation-exercise/docs/RTM.md) |

---

<details>
<summary><strong>Academic &amp; Submission Metadata (ITM Skills University)</strong></summary>

| Field | Details |
| :--- | :--- |
| **Institution** | ITM Skills University |
| **Program** | B.Tech Computer Science &amp; Engineering (2024–28) |
| **Examination** | Semester 6 · Sprint 2 Examination Projects |
| **Student Name** | Kishan Ravindranath Ojha |
| **Roll Number** | `1500096724160` |
| **Cohort** | Mark Zuckerberg |
| **Deliverables per Folder** | Source code, automated tests, documentation, interactive UI/CI configs, and a themed 4-page PDF case-study report |

</details>
