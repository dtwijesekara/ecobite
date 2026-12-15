'use strict';
// All browser requests enter through the Gateway. No secrets in source or storage.
const BASE = 'http://localhost:8080';
const $ = id => document.getElementById(id);
let active = null, editing = null;
const categories = { MEAT: 'Meat', BAKED_GOODS: 'Bakery', PRODUCE: 'Produce', CANNED: 'Canned food' };
function node(tag, text, cls) {
    const e = document.createElement(tag);
    if (text !== undefined)
        e.textContent = String(text);
    if (cls)
        e.className = cls;
    return e;
}
function notice(text, error = false) {
    $('notice').textContent = text;
    $('notice').className = error ? 'error' : '';
}
async function api(path, method = 'GET', body, admin = false) {
    const headers = {};
    if (body !== undefined)
        headers['Content-Type'] = 'application/json';
    if (admin)
        headers['X-Admin-Key'] = $('adminKey').value;
    const response = await fetch(BASE + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
    const text = await response.text();
    let data;
    try {
        data = text ? JSON.parse(text) : null;
    } catch {
        data = text;
    }
    if (!response.ok)
        throw new Error(`${response.status}: ${data?.message || data?.error || response.statusText || 'Request failed'}`);
    return data;
}
function action(element, fn) {
    element.addEventListener(element.tagName === 'FORM' ? 'submit' : 'click', async e => {
        e.preventDefault();
        const buttons = element.tagName === 'FORM' ? [...element.querySelectorAll('button')] : [element];
        buttons.forEach(b => b.disabled = true);
        try {
            await fn(e);
        } catch (err) {
            notice(err.message, true);
        } finally {
            buttons.forEach(b => b.disabled = false);
        }
    });
}
const values = f => Object.fromEntries(new FormData(f));
function role(required) {
    if (!active || active.partnerType !== required || active.verificationStatus !== 'VERIFIED')
        throw new Error('Select a VERIFIED ' + required + ' partner first.');
    return active.partnerId;
}
function tile(parent, title, lines) {
    const el = node('article', undefined, 'tile');
    el.append(node('h3', title));
    lines.forEach(x => el.append(node('p', x)));
    parent.append(el);
    return el;
}
function button(parent, text, fn) {
    const b = node('button', text, 'secondary');
    b.type = 'button';
    parent.append(b);
    action(b, fn);
}
function reset(container, items) {
    container.replaceChildren();
    if (!items.length)
        container.append(node('p', 'No matching records found.', 'empty'));
}
async function impact() {
    $('impactState').textContent = 'Refreshing impact totals…';
    try {
        const s = await api('/api/impact/summary');
        for (const k of ['totalClaims', 'totalWeightKg', 'totalEstimatedCo2eKg', 'totalEstimatedMeals']) {
            $(k).textContent = Number(s[k]).toLocaleString(undefined, { maximumFractionDigits: 2 });
        }
        $('impactState').textContent = 'Updated at ' + new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    } catch (error) {
        $('impactState').textContent = 'Impact service unavailable. Refresh to try again.';
        throw error;
    }
}
async function choose(id) {
    active = await api('/api/partners/' + id);
    $('activePartner').textContent = `#${active.partnerId} · ${active.name} · ${active.partnerType} · ${active.verificationStatus}`;
    editing = null;
    $('listing').reset();
    $('publish').textContent = 'Publish donation';
    $('cancelEdit').hidden = true;
    $('receipt').hidden = true;
    $('receipt').replaceChildren();
    $('mine').replaceChildren(node('p', 'Refresh to view this donor’s listings.', 'empty'));
}
function toggleRole() {
    const donor = $('role').value === 'DONOR';
    $('donorFields').hidden = !donor;
    $('charityFields').hidden = donor;
}
$('role').addEventListener('change', toggleRole);
toggleRole();
document.querySelectorAll('.categories').forEach(s => {
    if (s.dataset.all)
        s.append(new Option('All categories', ''));
    Object.entries(categories).forEach(([k, v]) => s.append(new Option(v, k)));
});
action($('register'), async () => {
    const v = values($('register'));
    const body = { name: v.name, email: v.email, phone: v.phone, address: v.address };
    if (v.role === 'DONOR') {
        body.businessType = v.businessType;
        if (v.hygieneRating !== '')
            body.hygieneRating = Number(v.hygieneRating);
    } else {
        body.registrationNumber = v.registrationNumber;
        body.serviceArea = v.serviceArea;
        if (v.capacity !== '')
            body.capacity = Number(v.capacity);
    }
    const p = await api('/api/partners/' + (v.role === 'DONOR' ? 'donors' : 'charities'), 'POST', body);
    $('selectPartner').elements.id.value = p.partnerId;
    await choose(p.partnerId);
    notice('Registered partner #' + p.partnerId + '. Await administrator approval.');
});
action($('selectPartner'), async () => {
    await choose(values($('selectPartner')).id);
    notice('Partner selected.');
});
action($('refreshPartners'), async () => {
    const items = await api('/api/partners');
    reset($('partnerList'), items);
    items.forEach(p => {
        const t = tile($('partnerList'), p.name, [`#${p.partnerId} · ${p.partnerType} · ${p.verificationStatus}`]);
        button(t, 'Select', async () => {
            $('selectPartner').elements.id.value = p.partnerId;
            await choose(p.partnerId);
            notice('Partner selected.');
        });
    });
});
async function mine() {
    const id = role('DONOR');
    const items = (await api('/api/listings')).filter(x => x.donorId === id);
    reset($('mine'), items);
    items.forEach(x => {
        const t = tile($('mine'), x.foodTitle, [`${x.weightKg} kg · ${categories[x.category]} · ${x.status}`, `Listing #${x.id} · Expires ${x.expiryTime}`]);
        if (x.status === 'AVAILABLE')
            button(t, 'Edit', () => {
                editing = x.id;
                const f = $('listing').elements;
                for (const k of ['foodTitle', 'category', 'weightKg', 'expiryTime']) f[k].value = x[k];
                $('publish').textContent = 'Save changes';
                $('cancelEdit').hidden = false;
            });
        if (['AVAILABLE', 'EXPIRED'].includes(x.status))
            button(t, 'Delete', async () => {
                if (!confirm('Delete this listing?'))
                    return;
                await api('/api/listings/' + x.id, 'DELETE');
                notice('Listing deleted.');
                await mine();
            });
    });
}
function clearEdit() {
    editing = null;
    $('listing').reset();
    $('publish').textContent = 'Publish donation';
    $('cancelEdit').hidden = true;
}
$('cancelEdit').onclick = clearEdit;
action($('listing'), async () => {
    const donorId = role('DONOR'), v = values($('listing'));
    if (new Date(v.expiryTime) <= new Date())
        throw new Error('Expiry must be in the future.');
    const payload = { donorId, foodTitle: v.foodTitle, category: v.category, weightKg: Number(v.weightKg), expiryTime: v.expiryTime.length === 16 ? v.expiryTime + ':00' : v.expiryTime };
    const x = await api('/api/listings' + (editing ? '/' + editing : ''), editing ? 'PUT' : 'POST', payload);
    clearEdit();
    notice('Saved listing #' + x.id);
    await mine();
});
action($('refreshMine'), mine);
async function search() {
    const v = values($('search')), q = new URLSearchParams();
    if (v.category)
        q.set('category', v.category);
    if (v.maxWeight)
        q.set('maxWeight', v.maxWeight);
    const items = await api('/api/listings/search?' + q);
    reset($('results'), items);
    items.forEach(x => {
        const t = tile($('results'), x.foodTitle, [`${x.weightKg} kg · ${categories[x.category]}`, `Expires ${x.expiryTime} · Listing #${x.id}`]);
        button(t, 'Reserve entire listing', async () => {
            const charityId = role('CHARITY');
            const c = await api('/api/claims', 'POST', { listingId: x.id, charityId });
            $('receipt').replaceChildren();
            $('receipt').hidden = false;
            tile($('receipt'), 'Reservation confirmed', [`Claim #${c.id}`, `Pickup code: ${c.pickupCode}`, `Donor: ${c.donorName || '—'}`, `Phone: ${c.donorPhone || '—'}`, `Address: ${c.donorAddress || '—'}`, 'Share the code with the donor at collection. Save the claim ID privately; no claim history endpoint exists.']);
            notice('Reservation confirmed.');
            await search();
        });
    });
}
action($('search'), search);
action($('complete'), async () => {
    const v = values($('complete'));
    const c = await api('/api/claims/' + v.id + '/complete', 'PUT', { pickupCode: v.pickupCode });
    if (c.completed !== true)
        throw new Error('Server did not confirm completion.');
    $('complete').reset();
    notice('Claim #' + c.id + ' completed.');
    await impact();
});
async function pending() {
    const items = await api('/api/admin/partners/pending', 'GET', undefined, true);
    reset($('pendingList'), items);
    items.forEach(p => {
        const t = tile($('pendingList'), p.name, [`#${p.partnerId} · ${p.partnerType}`]);
        button(t, 'Approve', async () => {
            await api(`/api/admin/partners/${p.partnerId}/approve`, 'PUT', undefined, true);
            notice('Partner approved. Refresh selected partner to see status.');
            await pending();
        });
        button(t, 'Reject', async () => {
            const reason = prompt('Reason for rejection');
            if (!reason?.trim())
                return;
            await api(`/api/admin/partners/${p.partnerId}/reject?` + new URLSearchParams({ reason: reason.trim() }), 'PUT', undefined, true);
            notice('Partner rejected.');
            await pending();
        });
    });
}
action($('pending'), pending);
action($('refreshImpact'), impact);
impact().catch(() => {});
