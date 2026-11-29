<!doctype html>
<html lang="uk"><head><meta charset="UTF-8"><title>Реєстрація — ЛР5</title>
<style>body{font:18px system-ui;max-width:620px;margin:60px auto;padding:0 24px}label{display:block;margin:20px 0}input{display:block;padding:10px;font:inherit;width:95%}button{padding:10px 25px;font:inherit} .error{color:#a00}</style>
</head><body><h1>Реєстрація користувача</h1>
<p>Новий користувач отримує роль User.</p>
<#if error??><p class="error">${error?html}</p></#if>
<form method="post" action="/registration">
<label>Логін<input name="username" required minlength="3" maxlength="100" pattern="[A-Za-z0-9_.-]{3,100}" autocomplete="username"></label>
<label>Пароль<input type="password" name="password" required minlength="4" maxlength="72" autocomplete="new-password"></label>
<button type="submit">Зареєструватися</button></form>
<p><a href="/login">Увійти</a> · <a href="/">Головна</a></p></body></html>
