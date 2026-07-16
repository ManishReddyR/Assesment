import { Component, inject, OnInit, signal } from '@angular/core';

import { Contact } from '../../models/contact';
import { AuthUser } from '../../models/auth';
import { ContactService } from '../../services/contact.services';
import { AuthService } from '../../services/auth.services';
import { ContactFormComponent } from '../../components/contact-form/contact-form';
import { ContactListComponent } from '../../components/contact-list/contact-list';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [ContactFormComponent, ContactListComponent],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class DashboardComponent implements OnInit {
  private readonly contactService = inject(ContactService);
  private readonly authService = inject(AuthService);

  readonly contacts = signal<Contact[]>([]);
  readonly isLoading = signal(false);
  readonly loadError = signal('');

  readonly currentUser = signal<AuthUser | null>(this.authService.currentUser());

  ngOnInit(): void {
    this.loadContacts();
    this.loadCurrentUser();
  }

  loadContacts(): void {
    this.isLoading.set(true);
    this.loadError.set('');

    this.contactService.getContacts().subscribe({
      next: (contacts) => {
        this.contacts.set(contacts);
        this.isLoading.set(false);
      },
      error: (error) => {
        console.error('Failed to load contacts:', error);
        this.loadError.set('Unable to load contacts.');
        this.isLoading.set(false);
      },
    });
  }

  loadCurrentUser(): void {
    this.authService.getCurrentUser().subscribe({
      next: (user) => {
        this.currentUser.set(user);
      },
      error: (error) => {
        console.error('Failed to load user:', error);
      },
    });
  }

  handleContactCreated(contact: Contact): void {
    this.contacts.update((currentContacts) => [...currentContacts, contact]);
  }

  logout(): void {
    this.authService.logout();
  }
}
