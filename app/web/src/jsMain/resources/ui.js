(() => {
  "use strict";
  const t = readerText;
  const lang = document.documentElement.lang;
  const count = new Intl.NumberFormat(lang);
  const percent = new Intl.NumberFormat(lang, {style: "percent"});
  const kib = new Intl.NumberFormat(lang, {minimumFractionDigits: 1, maximumFractionDigits: 1});
  const mib = new Intl.NumberFormat(lang, {minimumFractionDigits: 2, maximumFractionDigits: 2});
  const $ = id => document.getElementById(id);
  const esc = text => String(text).replaceAll("&", "&amp;").replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;").replaceAll('"', "&quot;");
  const btn = (action, label, symbol, css = "") =>
    `<button type="button" class="${css}" data-do="${action}">${symbol ? icon(symbol) : ""}${esc(label)}</button>`;
  const tool = (action, label, symbol) =>
    `<button type="button" class="tool" data-do="${action}" title="${esc(label)}" aria-label="${esc(label)}">${icon(symbol)}</button>`;
  const fileActions = () => btn("new", t.create, "plus", "primary") + btn("file", t.openFile, "upload");
  const supported = isSecureContext && !!navigator.bluetooth?.requestDevice;
  const dialog = $("dialog");
  const progress = $("busy");
  $("main").querySelector('[role="status"]').textContent = t.loading;
  progress.querySelector("progress").setAttribute("aria-label", t.progress);
  progress.querySelector("button").textContent = t.cancelOperation;
  const mdLimit = 256 * 1024;
  let api, state, selected, rename, source;
  let query = "", libraryScroll = 0, previewScroll = 0, textScroll = 0, preview = false;

  function validateName(input) {
    const name = input.value.trim();
    const error = !name ? t.emptyTitle
      : new TextEncoder().encode(name).length > 1024 ? t.longTitle : "";
    input.setCustomValidity(error);
    if (!error) return true;
    input.focus();
    input.reportValidity();
    return false;
  }
  function modal(title, content, actions, submit) {
    dialog.innerHTML = `<form><h2 id="heading">${esc(title)}</h2>${content}
      <footer>${actions}</footer></form>`;
    dialog.querySelector("form").onsubmit = event => {
      event.preventDefault();
      submit?.();
    };
    if (!dialog.open) dialog.showModal();
    dialog.scrollTop = 0;
    const heading = $("heading");
    if (heading.scrollHeight > heading.clientHeight + 1) {
      const expand = document.createElement("button");
      expand.className = "expand";
      expand.type = "button";
      expand.textContent = t.expand;
      expand.onclick = () => {
        expand.textContent = heading.classList.toggle("expanded") ? t.collapse : t.expand;
      };
      heading.after(expand);
    }
    const input = dialog.querySelector("input");
    input?.focus();
    input?.select();
  }
  const cancel = () => btn("close", t.cancel);
  function confirmAction(title, message, label, callback, danger = false) {
    const confirm = `<button type="submit" class="${danger ? "danger" : "primary"}">${esc(label)}</button>`;
    modal(title, `<p>${esc(message)}</p>`, cancel() + confirm, () => {
      dialog.close();
      callback();
    });
    if (danger) dialog.querySelector("button").focus();
  }
  function message(title, details) {
    modal(title, `<p>${esc(details)}</p>`, btn("close", t.ok, null, "primary"));
  }
  function requestTitle(title, name, submit, hint = "", label = t.save) {
    modal(title, `${hint}<input autofocus id="name" aria-label="${esc(t.title)}" maxlength="1024" value="${esc(name)}">`,
      cancel() + `<button type="submit" class="primary">${esc(label)}</button>`, () => {
        if (!validateName($("name"))) return;
        submit($("name").value.trim());
      });
    $("name").oninput = () => $("name").setCustomValidity("");
  }

  // Never apply a pending rename just because a device reconnected.
  function showRename() {
    const doc = state.documents.find(item => item.id === rename.id);
    const same = state.deviceId === rename.deviceId && !!doc;
    const changed = same && doc.titleHash !== rename.titleHash;
    const hint = changed ? t.titleChanged(doc.title)
      : same || state.error ? "" : t.titleUnavailable;
    const message = [state.error, hint].filter(Boolean).join("\n");
    requestTitle(t.rename, rename.name, value => {
      if (!same) return;
      if (value === doc.title) return action("close");
      rename.sending = true;
      api.rename(doc.id, value);
    }, message ? `<p role="status">${esc(message)}</p>` : "", changed ? t.replace : t.save);
    $("name").addEventListener("input", () => { rename.name = $("name").value; });
    if (!same) {
      const footer = dialog.querySelector("footer");
      footer.innerHTML = btn("close", t.close) +
        (state.device ? "" : btn("connect", t.connectWatch, "bluetooth", "primary"));
    }
  }
  function renderBar() {
    const device = state.device
      ? `<span class="device">${icon("watch")}<span>${esc(state.device)}</span></span>` +
        tool("refresh", t.refresh, "reset") + tool("disconnect", t.disconnectWatch, "logout")
      : "";
    const dark = document.body.classList.contains("night");
    $("bar").innerHTML = `${brand()}<div class="grow"></div>${device}
      ${tool("theme", dark ? t.lightTheme : t.darkTheme, dark ? "sun" : "moon")}`;
  }
  function landing() {
    const title = supported ? t.documents : t.noBluetooth;
    const text = supported ? api.openReaderHint
      : !isSecureContext ? t.insecure
      : t.unsupported;
    $("main").innerHTML = `<section class="landing">
      <div class="picture">${art(supported ? "connect" : "offline", esc(supported ? t.watchImage : t.noBluetooth))}</div>
      <div class="intro"><h1>${esc(title)}</h1><p>${esc(text)}</p>
      ${supported ? `<div class="actions">${btn("connect", t.connect, "bluetooth", "primary")}${btn("help", t.instructions)}</div>` : ""}
      <div class="actions offline">${fileActions()}</div></div></section>`;
  }
  function size(bytes) {
    if (bytes < 1024) return `${bytes} ${t.bytes}`;
    if (bytes < 1048576) return `${kib.format(bytes / 1024)} ${t.kib}`;
    return `${mib.format(bytes / 1048576)} ${t.mib}`;
  }
  function number(doc) {
    return state.documents.some(d => d.id !== doc.id && d.title === doc.title)
      ? ` · ${t.documentNumber(doc.id)}` : "";
  }
  function full() {
    return state.device && state.documents.length >= state.capacity;
  }
  function rows() {
    const matches = state.documents.filter(d => d.title.toLowerCase().includes(query.trim().toLowerCase()));
    $("rows").innerHTML = matches.map(d => `<div class="row" data-id="${d.id}">
      <button data-do="${d.available ? "open" : "menu"}" class="doc">
        ${fileIcon(d.markdown)}<span class="crop"><b>${esc(d.title)}</b>
        <small>${d.markdown ? "Markdown" : "TXT"} · ${esc(size(d.size))}${esc(number(d))}${d.issue ? " · " + esc(d.issue) : ""}</small></span>
      </button>${tool("menu", t.documentActions + number(d), "more")}</div>`).join("")
      || `<p class="empty">${esc(query ? t.noMatches : t.emptyLibrary)}</p>`;
  }
  function library() {
    $("main").innerHTML = `<section class="library">
      <div class="actions"><h1>${esc(t.library)}</h1><small>${esc(t.capacity(state.documents.length, state.capacity))}</small>
      <div class="grow"></div>${fileActions()}</div>
      ${full() && !state.hasPendingUpload ? `<p class="full">${esc(t.freeSpace)}</p>` : ""}
      <label class="search">${icon("search")}<input type="search" id="query" value="${esc(query)}" placeholder="${esc(t.search)}" aria-label="${esc(t.search)}"></label>
      <div id="rows"></div></section>`;
    $("query").oninput = event => { query = event.target.value; rows(); };
    rows();
    $("main").scrollTop = libraryScroll;
  }
  function documentMenu(doc) {
    selected = doc;
    if (doc.issue) {
      modal(doc.title, `<p><b>${esc(doc.issue)}</b><br>${esc(doc.guidance)}</p>
        <div class="menu">${btn("retry-edits", t.refresh, "reset")}
        ${btn("download-base", t.downloadOriginal, "download")}</div>`, btn("close", t.close));
      return;
    }
    const actions = btn("rename", t.rename, "edit") +
      btn("format", doc.markdown ? t.plainMode : t.markdownMode, "doc") +
      btn("download", t.download, "download") + btn("delete", t.deleteFromWatch, "trash", "red");
    modal(doc.title, `<p>${doc.markdown ? "Markdown" : "TXT"} · ${esc(size(doc.size))}${esc(number(doc))}</p>
      <div class="menu">${actions}</div>`, btn("close", t.close));
  }
  function download(doc, text) {
    const link = document.createElement("a");
    link.href = URL.createObjectURL(new Blob([text], {type: "text/plain;charset=utf-8"}));
    link.download = (doc.title.trim() || t.defaultName).replace(/[\\/:*?"<>|\x00-\x1f]/g, "_") + (doc.markdown ? ".md" : ".txt");
    link.click();
    setTimeout(() => URL.revokeObjectURL(link.href), 30000);
  }
  function editor() {
    preview = false;
    previewScroll = 0;
    source?.dispose();
    const d = state.draft;
    $("main").innerHTML = `<section class="editor">
      <h1 class="sr-only">${esc(t.editor)}</h1>
      <div class="toolbar">
        ${tool("back", t.closeDocument, "back")}
        <input id="title" placeholder="${esc(t.title)}" aria-label="${esc(t.title)}" maxlength="1024" ${d.id == null ? "" : "readonly"}>
        <div class="actions">
          <select id="format" aria-label="${esc(t.format)}"><option value="md">Markdown</option><option value="txt">TXT</option></select>
          ${tool("preview", t.preview, "eye")}${tool("export", t.download, "download")}
          ${btn("save", t.saveToWatch, "save", "primary")}
        </div>
      </div>
      <div id="stale" hidden>${btn("reload", t.reloadWatch, "reset")}</div>
      <div id="preview-limit" role="status" hidden>
        ${esc(t.previewLimit)}
        ${tool("hide-limit", t.hideHint, "x")}
      </div>
      <textarea id="text" placeholder="${esc(t.startWriting)}" aria-label="${esc(t.content)}" spellcheck="false"></textarea>
      <div id="preview" class="prose" tabindex="0" hidden></div>
      <footer><small id="status"></small><div class="grow"></div><small id="length"></small></footer>
    </section>`;
    $("title").value = d.title;
    $("format").value = d.markdown ? "md" : "txt";
    source = new ReaderSource($("text"), d.text, value => {
      if (value === null) {
        $("status").textContent = t.draft;
        document.querySelector('[data-do="save"]').disabled = false;
      } else api.edit(value, $("title").value, $("format").value === "md");
    });
    $("text").addEventListener("input", () => { $("preview-limit").hidden = true; });
    $("title").oninput = () => {
      $("title").setCustomValidity("");
      if (source.pending) source.flush();
      else api.edit(source.raw, $("title").value, $("format").value === "md");
    };
    $("format").onchange = () => {
      if (preview) togglePreview(false);
      $("title").oninput();
    };
    if (d.id == null && !d.title) $("title").focus();
    else $("text").focus();
  }

  function updateEditor() {
    const d = state.draft;
    $("title").readOnly = d.id != null;
    if ($("title").value !== d.title) $("title").value = d.title;
    $("format").value = d.markdown ? "md" : "txt";
    $("stale").hidden = !d.canReload;
    $("status").textContent = d.issue ? d.issue : d.stale ? t.stale
      : source.pending || d.needsDiscard ? t.draft
      : d.id == null ? t.notSent
      : state.device ? t.saved : t.disconnected;
    $("length").textContent = t.characters(count.format(d.text.length), d.text.length);
    const save = document.querySelector('[data-do="save"]');
    const label = d.issue ? t.saveCopy : state.device ? t.saveToWatch : t.connectWatch;
    if (save.title !== label) {
      save.title = label;
      save.innerHTML = icon(state.device ? "save" : "bluetooth") + esc(label);
    }
    save.disabled = !!state.device && d.id != null && !d.dirty && !source.pending;
    save.hidden = !supported;
  }

  function togglePreview(active) {
    if (active && $("text").textLength > mdLimit) {
      $("preview-limit").hidden = false;
      return;
    }
    if (source.pending) source.flush();
    if (active) textScroll = $("text").scrollTop;
    else previewScroll = $("preview").scrollTop;
    preview = active;
    $("text").hidden = active;
    $("preview").hidden = !active;
    const button = document.querySelector('[data-do="preview"]');
    button.innerHTML = icon(active ? "edit" : "eye");
    button.title = active ? t.edit : t.preview;
    button.setAttribute("aria-label", button.title);
    if (!active) {
      $("preview").replaceChildren();
      $("text").focus({preventScroll:true});
      $("text").scrollTop = textScroll;
      return;
    }
    const article = document.createElement("article");
    if (state.draft.markdown) article.innerHTML = renderMarkdown(source.raw);
    else {
      article.className = "plain";
      article.textContent = source.raw;
    }
    for (const box of article.querySelectorAll("input[data-at]")) {
      const row = box.parentNode;
      box.setAttribute("aria-label", row.textContent || t.completed);
      row.onclick = event => {
        if (event.target.closest("button, input, li") === row) box.click();
      };
      box.onchange = () => {
        const scroll = $("preview").scrollTop;
        source.toggle(Number(box.dataset.at), box.checked);
        $("preview").scrollTop = scroll;
        box.focus({preventScroll:true});
      };
    }
    $("preview").replaceChildren(article);
    $("preview").scrollTop = previewScroll;
    $("preview").focus({preventScroll:true});
  }
  function reportError() {
    if (state.canDiscardUpload) {
      modal(t.incomplete, `<p>${esc(state.error)}</p><p>${esc(t.retryHint)}</p>`,
        btn("close", t.backToDraft) + btn("discard-upload", t.discardUpload, null, "danger"));
      return;
    }
    const fullDraft = state.draft && state.draft.id == null && full();
    const conflict = state.conflict && state.draft && state.device;
    const actions = fullDraft ? btn("export", t.downloadDraft, "download", "primary")
      : conflict ? btn("copy", t.saveCopy, "copy", "primary") : "";
    modal(state.conflict ? t.conflict : t.failed,
      `<p>${esc(state.error)}</p>`, btn("close", t.close) + actions);
  }

  function render(next) {
    const prev = state;
    state = next;
    if (!prev || state.device !== prev.device || !!prev.draft !== !!state.draft) renderBar();
    if ($("rows")) libraryScroll = $("main").scrollTop;
    if (prev?.draft && !state.draft) {
      source.dispose();
      source = null;
    }
    if (state.draft) {
      if (!prev?.draft || prev.draft.key !== state.draft.key) editor();
      updateEditor();
    } else if (state.device) {
      if (!state.busy || !$("rows")) library();
    } else if (prev?.draft || prev?.device || !prev) {
      query = "";
      selected = null;
      libraryScroll = 0;
      landing();
    }
    if (state.busy) {
      $("operation").textContent = state.code ? t.compareCode : state.busy;
      $("pair").innerHTML = (state.code ? `<strong>${esc(state.code)}</strong>` : "")
        + (state.busyHint ? `<p>${esc(state.busyHint)}</p>` : "");
      const meter = progress.querySelector("progress");
      if (state.progress == null) meter.removeAttribute("value");
      else meter.value = state.progress;
      const finishing = state.saving ? t.finishing : t.checking;
      $("percent").textContent = state.progress == null ? "" : state.progress === 99 ? finishing : percent.format(state.progress / 100);
      progress.querySelector("button").hidden = !state.canCancel;
      if (!progress.open) progress.showModal();
      return;
    }
    progress.close();
    if (rename) {
      const applied = rename.sending && state.documents.some(d => d.id === rename.id && d.title === rename.name.trim());
      if (applied && !state.error) {
        rename = null;
        dialog.close();
      } else {
        rename.sending = false;
        showRename();
      }
    } else if (state.error && (state.error !== prev?.error || prev?.busy)) reportError();
  }

  function action(name) {
    const d = state.draft;
    const pending = source?.pending;
    if (pending && name !== "preview" && name !== "hide-limit") source.flush();
    switch (name) {
      case "theme": document.body.classList.toggle("night"); renderBar(); break;
      case "help": message(t.connection, t.connectionHelp(api.openReaderHint)); break;
      case "connect": api.connect(); break;
      case "disconnect": api.disconnect(); break;
      case "refresh": api.refresh(); break;
      case "cancel": api.cancel(); break;
      case "close": rename = null; dialog.close(); break;
      case "discard-upload": dialog.close(); api.discardUpload(); break;
      case "new":
      case "file":
        if (full() && !state.hasPendingUpload) message(t.libraryFull, t.libraryFullHint);
        else if (name === "new") api.create();
        else $("file").click();
        break;
      case "rename":
        rename = {id:selected.id, deviceId:state.deviceId, titleHash:selected.titleHash, name:selected.title};
        showRename();
        break;
      case "format": dialog.close(); api.format(selected.id, !selected.markdown); break;
      case "retry-edits": dialog.close(); api.refresh(); break;
      case "download-base": {
        const doc = selected;
        confirmAction(t.confirmDownload,
          t.downloadWarning(doc.title),
          t.download, () => api.downloadBase(doc.id, text => download({...doc, title:t.originalName(doc.title)}, text)));
        break;
      }
      case "download": {
        const doc = selected;
        dialog.close();
        api.download(doc.id, text => download(doc, text));
        break;
      }
      case "delete":
        confirmAction(t.confirmDelete + number(selected),
          t.deleteWarning(selected.title),
          t.delete, () => api.delete(selected.id), true);
        break;
      case "preview": togglePreview(!preview); break;
      case "hide-limit": $("preview-limit").hidden = true; break;
      case "export":
        dialog.close();
        download(d, source.raw);
        break;
      case "reload":
        if (pending || d.dirty) confirmAction(t.confirmReload, t.reloadWarning,
          t.reload, api.reloadDraft, true);
        else api.reloadDraft();
        break;
      case "back":
        if (pending || d.needsDiscard) confirmAction(t.confirmClose, t.discardWarning, t.close, api.dismiss, true);
        else api.dismiss();
        break;
      case "copy":
        requestTitle(t.saveCopy, t.copyName(d.title), title => {
          dialog.close();
          api.save(title, d.markdown, true);
        });
        break;
      case "save":
        if (!state.device) api.connect();
        else if (d.issue) action("copy");
        else if (!pending && d.formatOnly) api.save(d.title, d.markdown, false);
        else if (d.id != null) confirmAction(t.confirmReplace,
          t.replaceWarning(d.title),
          t.save, () => api.save(d.title, d.markdown, false));
        else if (validateName($("title"))) api.save($("title").value, d.markdown, false);
        break;
    }
  }
  function start(controller) {
    api = controller;
    document.body.classList.toggle("night", matchMedia("(prefers-color-scheme: dark)").matches);
    dialog.oncancel = () => { rename = null; };
    dialog.onclose = () => { if (state.error) api.clearError(); };
    progress.oncancel = event => { event.preventDefault(); if (state.canCancel) api.cancel(); };
    document.addEventListener("click", event => {
      const button = event.target.closest("button");
      if (!button) return;
      if (button.dataset.url) return message(t.link, button.dataset.url);
      const name = button.dataset.do;
      if (!name) return;
      if (name === "menu" || name === "open") {
        const id = Number(button.closest("[data-id]").dataset.id);
        const doc = state.documents.find(d => d.id === id);
        return name === "menu" ? documentMenu(doc) : api.open(doc.id);
      }
      action(name);
    });
    $("file").onchange = event => {
      const file = event.target.files[0];
      event.target.value = "";
      if (!file) return;
      if (file.size > api.limit) return message(t.tooLarge, t.sizeLimit(size(api.limit)));
      api.importFile(file.name, file);
    };
    window.addEventListener("beforeunload", e => {
      if (source?.pending || state?.draft?.needsDiscard || state?.busy || rename) {
        e.preventDefault();
        e.returnValue = true;
      }
    });
    document.addEventListener("keydown", event => {
      if (dialog.open || progress.open || !state.draft) return;
      if ((event.ctrlKey || event.metaKey) && event.code === "KeyS") {
        event.preventDefault();
        document.querySelector(supported ? '[data-do="save"]' : '[data-do="export"]').click();
      }
    });
  }
  window.ReaderUi = {
    start, render,
    failed() {
      $("main").querySelector('[role="status"]').textContent =
        location.protocol === "file:" ? t.fileProtocol : t.loadFailed;
    }
  };
})();
