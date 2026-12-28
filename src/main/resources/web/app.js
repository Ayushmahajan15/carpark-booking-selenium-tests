$(function () {
  function form() {
    return { plate: $('#plate').val(), entry: $('#entry').val(), exit: $('#exit').val(), zone: $('#zone').val() };
  }

  function send(path, data) {
    $('#price, #error').text('');
    $('button').prop('disabled', true);
    return $.ajax({ url: path, method: 'POST', contentType: 'application/json', data: JSON.stringify(data) })
      .fail(function (xhr) {
        $('#error').text((xhr.responseJSON && xhr.responseJSON.error) || 'Something went wrong, please try again');
      })
      .always(function () { $('button').prop('disabled', false); });
  }

  $('#quote').on('click', function () {
    send('/api/quote', form()).done(function (r) { $('#price').text('Price: ₹' + r.price); });
  });

  $('#booking-form').on('submit', function (event) {
    event.preventDefault();
    send('/api/bookings', form()).done(function (b) {
      var row = $('<tr>').attr('data-reference', b.reference);
      // .text() keeps user input from being treated as HTML
      [b.reference, b.plate, b.zone, '₹' + b.price].forEach(function (v) { $('<td>').text(v).appendTo(row); });
      $('<button type="button" class="cancel">').text('Cancel').appendTo($('<td>').appendTo(row));
      $('#bookings').append(row);
      $('#price').text('Booked: ' + b.reference);
    });
  });

  $('#bookings').on('click', '.cancel', function () {
    var row = $(this).closest('tr');
    send('/api/cancel', { reference: row.attr('data-reference') }).done(function () {
      row.remove();
      $('#price').text('Booking cancelled');
    });
  });
});
