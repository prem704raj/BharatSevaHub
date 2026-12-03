# Unreleased language drafts

The Bodo (`brx.json`) and Kashmiri (`ks.json`) files in this folder are
machine-translated drafts of app interface phrases, state names and categories.
They were generated from public app text using the unauthenticated Bhasini
translation API and its IndicTrans2 model. They are not reviewed translations,
and they are deliberately outside Android assets and the language picker.

The initial Kashmiri draft has a known generation problem: several short
labels, including “Home”, contain long repeated text. Do not ship it as-is;
retranslate those entries and have a native speaker review the full pack.
The preview-pack checks also flag unusually long or repeated machine output;
passing those checks does not establish translation quality or accuracy.

Before either language is offered in the app:

1. Translate every active catalogue description and all remaining app text.
2. Have a native speaker review the interface, descriptions and disclaimer.
3. Test font rendering, small screens, search, navigation and (for Kashmiri)
   right-to-left layout on a device.
4. Move only a complete, explicitly labelled preview or reviewed pack into
   `app/src/main/assets/translations/` and add the language to `AppLanguages`.

The service's free unauthenticated character allowance is limited. Do not
send personal, account or user search data to the service while completing
the translations.
