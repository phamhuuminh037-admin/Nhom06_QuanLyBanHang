/* Tiện ích giao diện. Trang vẫn dùng được các chức năng chính nếu JavaScript bị tắt. */
(function () {
    'use strict';

    /* 1. Hộp xác nhận thay cho confirm(): thêm data-confirm="câu hỏi" vào nút submit */
    const modalEl = document.getElementById('confirmModal');
    let confirmed = false;
    document.addEventListener('click', function (e) {
        const btn = e.target.closest('button[data-confirm]');
        if (!btn || confirmed) return;
        e.preventDefault();
        // Còn ô bắt buộc chưa nhập thì báo ngay, chưa cần hỏi xác nhận
        if (btn.form && !btn.form.reportValidity()) return;
        if (!modalEl || !window.bootstrap) {
            if (window.confirm(btn.dataset.confirm)) submitBy(btn);
            return;
        }
        modalEl.querySelector('.modal-body').textContent = btn.dataset.confirm;
        const ok = modalEl.querySelector('[data-ok]');
        ok.className = 'btn ' + (btn.dataset.danger !== undefined ? 'btn-danger' : 'btn-primary');
        ok.textContent = btn.dataset.ok || 'Đồng ý';
        ok.onclick = function () { submitBy(btn); };
        bootstrap.Modal.getOrCreateInstance(modalEl).show();
    });
    function submitBy(btn) {
        confirmed = true;
        btn.click();
        confirmed = false;
    }
    if (modalEl) modalEl.addEventListener('shown.bs.modal', () => modalEl.querySelector('[data-ok]').focus());

    /* 2. Chặn bấm đúp gửi form hai lần */
    document.addEventListener('submit', function (e) {
        const f = e.target;
        if (f.method !== 'post') return;
        if (f.dataset.sent) { e.preventDefault(); return; }
        f.dataset.sent = '1';
        sessionStorage.setItem('scroll', JSON.stringify([location.pathname, window.scrollY]));
    });
    window.addEventListener('pageshow', () => document.querySelectorAll('form[data-sent]').forEach(f => delete f.dataset.sent));

    /* 3. Giữ vị trí cuộn sau khi thêm/sửa hàng trên cùng một trang */
    const saved = JSON.parse(sessionStorage.getItem('scroll') || 'null');
    sessionStorage.removeItem('scroll');
    if (saved && saved[0] === location.pathname) window.scrollTo(0, saved[1]);

    /* 4. Đổi bộ lọc là lọc ngay; bấm vào dòng là mở chi tiết */
    document.querySelectorAll('select[data-auto]').forEach(s => s.addEventListener('change', () => s.form.submit()));
    document.addEventListener('click', function (e) {
        const row = e.target.closest('tr[data-href]');
        if (row && !e.target.closest('a,button,input,form') && !String(getSelection())) location.href = row.dataset.href;
    });

    /* 5. Tự ẩn thông báo thành công */
    document.querySelectorAll('.flash-wrap .alert-success').forEach(a => setTimeout(() => a.remove(), 5000));

    /* 6. Hiện / ẩn mật khẩu */
    document.querySelectorAll('[data-toggle-pass]').forEach(b => b.addEventListener('click', function () {
        const input = document.getElementById(b.dataset.togglePass);
        const show = input.type === 'password';
        input.type = show ? 'text' : 'password';
        b.setAttribute('aria-label', show ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');
        b.querySelector('i').className = show ? 'bi bi-eye-slash' : 'bi bi-eye';
    }));

    /* 7. Màn hình bán hàng */
    document.querySelectorAll('.stepper').forEach(function (form) {
        const input = form.querySelector('input[name=quantity]');
        form.querySelectorAll('[data-step]').forEach(b => b.addEventListener('click', function () {
            input.value = Math.max(0, (parseInt(input.value, 10) || 0) + Number(b.dataset.step));
            form.requestSubmit();
        }));
        input.addEventListener('change', function () {
            if (input.value === '') input.value = input.defaultValue;
            form.requestSubmit();
        });
    });

    const checkout = document.getElementById('checkout');
    if (checkout) {
        const KEY = 'checkout';
        const address = checkout.querySelector('[name=shippingAddress]');
        const note = checkout.querySelector('[name=note]');
        const box = document.getElementById('addressBox');
        const channel = () => checkout.querySelector('[name=channel]:checked');
        // Chỉ hỏi địa chỉ khi phải giao hàng; bán tại quầy thì không gửi địa chỉ
        const sync = function () {
            const store = channel() && channel().value === 'STORE';
            box.hidden = store;
            address.disabled = store;
        };
        // Nhớ kênh bán, địa chỉ, ghi chú khi trang tải lại do thêm bớt hàng
        const customer = checkout.dataset.customer || '';
        if (checkout.dataset.empty === 'true') sessionStorage.removeItem(KEY);
        const old = JSON.parse(sessionStorage.getItem(KEY) || 'null');
        if (old) {
            const radio = checkout.querySelector('[name=channel][value="' + old.channel + '"]');
            if (radio) radio.checked = true;
            note.value = old.note;
            if (old.customer === customer) address.value = old.address;
        }
        checkout.addEventListener('input', function () {
            sync();
            sessionStorage.setItem(KEY, JSON.stringify({
                customer: customer, channel: channel() && channel().value, address: address.value, note: note.value
            }));
        });
        // Đã gửi đơn thì xóa dữ liệu nhớ tạm; nếu máy chủ báo lỗi, form được điền lại từ máy chủ
        checkout.addEventListener('submit', () => sessionStorage.removeItem(KEY));
        sync();
    }
})();
