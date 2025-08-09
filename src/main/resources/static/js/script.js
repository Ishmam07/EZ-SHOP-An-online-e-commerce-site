$(function () {

    // Custom validator methods
    jQuery.validator.addMethod('lettersonly', function (value, element) {
        return /^[^-\s][a-zA-Z_\s-]+$/.test(value);
    });

    jQuery.validator.addMethod('space', function (value, element) {
        return /^[^\s]+$/.test(value);
    });

    jQuery.validator.addMethod('all', function (value, element) {
        return /^[^-\s][a-zA-Z0-9_,.\s-]+$/.test(value);
    });

    jQuery.validator.addMethod('numericOnly', function (value, element) {
        return /^[0-9]+$/.test(value);
    });

    // Reset Password Validation
    var $resetPassword = $("#resetPassword");

    $resetPassword.validate({

        rules: {
            password: {
                required: true,
                space: true
            },
            confirmPassword: {
                required: true,
                space: true,
                equalTo: '#pass'
            }
        },
        messages: {
            password: {
                required: 'Password is required',
                space: 'Space not allowed'
            },
            confirmPassword: {
                required: 'Confirm password is required',
                space: 'Space not allowed',
                equalTo: 'Password mismatch'
            }
        }
    });

    // You can also add other validations (userRegister, orders) here or separate files
});
