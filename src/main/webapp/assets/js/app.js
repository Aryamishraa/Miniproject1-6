$(function () {
  $("#registerForm").on("submit", function () {
    var password = $("#password").val();
    var confirm = $("#confirmPassword").val();
    if (password.length < 8) { alert("Password must contain at least 8 characters."); return false; }
    if (password !== confirm) { alert("Passwords do not match."); return false; }
  });
  $("#loginForm").on("submit", function () {
    if (!$('input[name="email"]').val() || !$('input[name="password"]').val()) { alert("Email and password are required."); return false; }
  });
  $("#courseForm").on("submit", function () {
    var valid = true;
    $(this).find("input[required]").each(function () { if (!$(this).val()) valid = false; });
    if (!valid) { alert("Please complete all course fields."); return false; }
  });
  $(".course-card").each(function () {
    var card = $(this);
    var id = card.data("course-id");
    if (!id) return;
    $.get(card.closest("body").length ? contextPath("/api/seats") : "/api/seats", {courseId:id}, function (data) {
      card.find(".seat-count").text(data.availableSeats + " seats");
      if (!data.registrationAvailable) {
        var form = card.find("form");
        if (form.length) form.replaceWith('<button class="btn registered" disabled>Course full</button>');
      }
    });
  });
  function contextPath(path) {
    var meta = window.location.pathname.split("/")[1];
    return meta ? "/" + meta + path : path;
  }
});
