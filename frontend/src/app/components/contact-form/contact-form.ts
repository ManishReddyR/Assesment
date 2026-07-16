import { Component, inject, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Contact } from '../../models/contact';
import { ContactService } from '../../services/contact.services';

@Component({
  selector: 'app-contact-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './contact-form.html',
  styleUrl: './contact-form.css',
})
export class ContactFormComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly contactService = inject(ContactService);

  readonly contactCreated = output<Contact>();

  isSubmitting = false;
  serverError = '';
  successMessage = '';

  contactForm = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(3)]],
    address: ['', Validators.required],
    phone: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
  });

  get name() {
    return this.contactForm.controls.name;
  }

  get address() {
    return this.contactForm.controls.address;
  }

  get phone() {
    return this.contactForm.controls.phone;
  }

  submitContact(): void {
    this.serverError = '';
    this.successMessage = '';

    if (this.contactForm.invalid) {
      this.contactForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;

    const contact: Contact = this.contactForm.getRawValue();

    this.contactService.createContact(contact).subscribe({
      next: (createdContact) => {
        this.contactCreated.emit(createdContact);

        this.contactForm.reset({
          name: '',
          address: '',
          phone: '',
        });

        this.successMessage = 'Contact added successfully.';
        this.isSubmitting = false;
      },
      error: (error) => {
        console.error('Failed to create contact:', error);

        this.serverError =
          error?.error?.error === 'Validation failed'
            ? 'Please check the entered information.'
            : 'Unable to save the contact. Please try again.';

        this.isSubmitting = false;
      },
    });
  }
}
