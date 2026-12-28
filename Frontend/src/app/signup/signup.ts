import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../shared/services/auth-service';
import { ActivatedRoute, Router } from '@angular/router';
import { NotificationService } from '../shared/services/notification-service';
import { ErrorHandlerService } from '../shared/services/error-handler-service';
import { email } from '@angular/forms/signals';

@Component({
  selector: 'app-signup',
  standalone: false,
  templateUrl: './signup.html',
  styleUrl: './signup.css',
})
export class Signup implements OnInit {
  hidePassword = true;
  hideConfirmPassword = true;
  signupForm!: FormGroup;
  loading = false;

  constructor(private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
    private notification: NotificationService,
    private errorHandlerService: ErrorHandlerService
  ) {
    this.signupForm = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required],
      
    },{
      validators: this.authService.passwordMatchValidator(
      'confirmPassword'
    )
    });

  }

  ngOnInit(): void {
     if(this.authService.isLoggedIn()){
      this.authService.redirectBasedOnRole();
     }
    const email = this.route.snapshot.queryParams['email'];
    if (email) {
      this.signupForm.patchValue({ email: email });
      console.log(email)
    }
  }

  submit() {
  // Start loading
  this.loading = true;

  // Prepare data from form
  const formData = this.signupForm.value;
  const data = {
    fullName: formData.fullName,
    email: formData.email?.trim().toLowerCase(),
    password: formData.password
  };

  // Call signup service
  this.authService.signup(data).subscribe({
    next: (response: any) => {
      // Show success notification
      this.notification.success(response?.message);

      // Wrap loading update in setTimeout to fix NG0100
      setTimeout(() => {
        this.loading = false;
        // Navigate to login
        this.router.navigate(['/login']);
      });
    },
    error: (err) => {
    
      setTimeout(() => this.loading = false);

     
      this.errorHandlerService.handle(err, 'Registration failed. Please try again.');
    }
  });
}

}
